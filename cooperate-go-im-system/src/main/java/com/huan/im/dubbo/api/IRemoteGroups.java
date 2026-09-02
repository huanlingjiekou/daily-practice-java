package com.huan.im.dubbo.api;

import org.apache.dubbo.config.annotation.DubboService;

import java.util.List;
import java.util.Set;

public  interface IRemoteGroups {


        Set<String> getGroupMembers(String groupId);
}
