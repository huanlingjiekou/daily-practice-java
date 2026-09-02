package com.huan.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.huan.im.domain.po.GroupMembers;
import com.huan.im.service.GroupMembersService;
import com.huan.im.mapper.GroupMembersMapper;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
* @author huanlingjiekou
* @description 针对表【group_members】的数据库操作Service实现
* @createDate 2026-09-01 10:39:52
*/
@Service
@RequiredArgsConstructor
public class GroupMembersServiceImpl extends ServiceImpl<GroupMembersMapper, GroupMembers>
    implements GroupMembersService{

    private final GroupMembersService groupMembersService;
    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;


    public List<Long> reflashGroupMenbers(String groupId) {
        String key = "group:info:" + groupId;

        // 1. 从数据库查询最新的群成员数据
        List<GroupMembers> list = groupMembersService.lambdaQuery()
                .eq(GroupMembers::getGroupId, groupId)
                .list();

        // 2. 提取 userId 并转为 Set 去重（假设 GroupMembers 中的 userId 为 String 类型）
        Set<String> userIds = list.stream()
                .map(GroupMembers::getUserId)
                .collect(Collectors.toSet());

        // 3. 先删除旧缓存，再写入新缓存（全量覆盖，保证数据一致性）
        redisTemplate.delete(key);
        if (!userIds.isEmpty()) {
            redisTemplate.opsForSet().add(key, userIds.toArray(new String[0]));
            // 4. 设置兜底过期时间（例如 24 小时），防止极端情况下缓存永不失效导致内存泄漏
            redisTemplate.expire(key, 24, TimeUnit.HOURS);
        }

        // 5. 将 String 类型的 userId 转换为 Long 并返回给调用方
        return userIds.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }



    @Override
    public List<Long> getGroupMembers(String groupId) {
        String key = "group:info:" + groupId;
        String lockKey = "lock:" + key;

        // 1. 尝试直接从缓存获取
        Set<String> members = redisTemplate.opsForSet().members(key);
        if (members != null && !members.isEmpty()) {
            return members.stream().map(Long::valueOf).collect(Collectors.toList());
        }

        // 2. 缓存未命中，尝试获取 Redisson 分布式锁（防止击穿）
        RLock lock = redissonClient.getLock(lockKey);
        boolean isLocked = false;

        try {
            // 尝试获取锁：最多等待 2 秒，获取成功后锁在 5 秒后自动释放
            isLocked = lock.tryLock(2, 5, TimeUnit.SECONDS);

            if (isLocked) {
                // 3. 【双重检查】拿到锁后，再次检查缓存
                // （因为可能有其他线程刚刚建好缓存并释放了锁）
                members = redisTemplate.opsForSet().members(key);
                if (members != null && !members.isEmpty()) {
                    return members.stream().map(Long::valueOf).collect(Collectors.toList());
                }

                // 4. 真正去查数据库并重建缓存（直接复用无锁刷新方法）
                return reflashGroupMenbers(groupId);

            } else {
                // 5. 等待超时，依然没拿到锁，且再次检查缓存也没有
                // 说明数据库查询极慢或系统过载，直接返回 null 保护系统
                return null;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            // 6. 释放锁（Redisson 内部会判断当前线程是否持有该锁，安全释放）
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

}




