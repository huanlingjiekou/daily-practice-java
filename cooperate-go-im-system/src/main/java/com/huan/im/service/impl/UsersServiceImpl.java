package com.huan.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.huan.im.domain.po.Users;
import com.huan.im.service.UsersService;
import com.huan.im.mapper.UsersMapper;
import org.springframework.stereotype.Service;

/**
* @author huanlingjiekou
* @description 针对表【users】的数据库操作Service实现
* @createDate 2026-09-01 10:39:52
*/
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
    implements UsersService{

}




