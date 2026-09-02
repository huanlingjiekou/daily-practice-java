package com.huan.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huan.im.domain.po.Groups;
import com.huan.im.service.GroupsService;
import com.huan.im.mapper.GroupsMapper;
import org.springframework.stereotype.Service;

/**
* @author huanlingjiekou
* @description 针对表【groups】的数据库操作Service实现
* @createDate 2026-09-01 10:39:52
*/
@Service
public class GroupsServiceImpl extends ServiceImpl<GroupsMapper, Groups>
    implements GroupsService{

}




