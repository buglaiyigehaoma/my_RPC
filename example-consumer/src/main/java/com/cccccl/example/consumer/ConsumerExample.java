package com.cccccl.example.consumer;

import com.cccccl.crpc.bootstrap.ConsumerBootstrap;
import com.cccccl.crpc.config.RpcConfig;
import com.cccccl.crpc.proxy.ServiceProxyFactory;
import com.cccccl.crpc.utils.ConfigUtils;
import com.cccccl.example.common.model.User;
import com.cccccl.example.common.service.UserService;

/**
 * 简易消费者示例
 */
public class ConsumerExample {
    public static void main(String[] args) {
        // 服务提供者初始化
        ConsumerBootstrap.init();
        // 获取代理
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("cccccl");
        // 调用
        User newUser = userService.getUser(user);
        User newUser2 = userService.getUser(user);
//        User newUser3 = userService.getUser(user);
        if (newUser != null) {
            System.out.println(newUser.getName());
        } else {
            System.out.println("user == null");
        }
    }
}
