package com.huan.im.dubbo.api;

import com.huan.im.proto.GroupRequest;
import com.huan.im.proto.GroupResponse;
import org.apache.dubbo.config.annotation.DubboService;

import java.util.List;
import java.util.Set;

public interface IRemoteGroups {
        // 参数和返回值直接使用生成的 Protobuf 类
        GroupResponse getGroupMembers(GroupRequest request);;
}
