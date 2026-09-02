package com.huan.im.dubbo.provider;

import com.huan.im.annotation.DistributedLock;
import com.huan.im.domain.po.GroupMembers;
import com.huan.im.dubbo.api.IRemoteGroups;
import com.huan.im.service.GroupMembersService;
import com.huan.im.service.GroupsService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@DubboService(version = "1.1.0")
public class IRemoteGroupsImpl implements IRemoteGroups {
    private final GroupMembersService groupMembersService;



    @Override
    public Set<String> getGroupMembers(String groupId){
        return  groupMembersService.getGroupMembers(groupId);
    }
}
