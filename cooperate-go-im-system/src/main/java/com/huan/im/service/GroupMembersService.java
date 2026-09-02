package com.huan.im.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.huan.im.domain.po.GroupMembers;

import java.util.List;
import java.util.Set;

/**
* @author huanlingjiekou
* @description 针对表【group_members】的数据库操作Service
* @createDate 2026-09-01 10:39:52
*/
public interface GroupMembersService extends IService<GroupMembers> {

     Set<String> getGroupMembers(String groupId);
}
