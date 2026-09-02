package com.huan.im.dubbo.api;

import org.apache.dubbo.config.annotation.DubboService;

import java.util.List;
@DubboService(version = "1.1.0")
public  interface IRemoteGroups {
        List<Long> getGroupMembers(String groupId);
}
