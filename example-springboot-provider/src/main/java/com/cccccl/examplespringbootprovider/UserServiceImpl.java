package com.cccccl.examplespringbootprovider;


import com.cccccl.ccccclrpcspringbootstarter.annotation.RpcService;
import com.cccccl.example.common.model.User;
import com.cccccl.example.common.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 *
 */
@Service
@RpcService
public class UserServiceImpl implements UserService {

    public User getUser(User user) {
        System.out.println("用户名：" + user.getName());
        return user;
    }
}
