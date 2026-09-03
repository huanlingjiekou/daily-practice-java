package com.huan.im.dubbo.provider;

import com.huan.im.annotation.DistributedLock;
import com.huan.im.domain.po.GroupMembers;
import com.huan.im.dubbo.api.IRemoteGroups;
import com.huan.im.proto.GroupRequest;
import com.huan.im.proto.GroupResponse;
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
    public GroupResponse getGroupMembers(GroupRequest request) {
        // 3. 从 Protobuf 请求对象中拆出原有的 String 参数
        String groupId = request.getGroupId();

        // 4. 调用你原有的业务逻辑
        Set<String> members = groupMembersService.getGroupMembers(groupId);

        // 5. 将原有的 Set 组装成 Protobuf 响应对象并返回
        return GroupResponse.newBuilder()
                .addAllMembers(members) // ⭐ 核心方法：直接把 Set 加进去
                .build();
    }
}
