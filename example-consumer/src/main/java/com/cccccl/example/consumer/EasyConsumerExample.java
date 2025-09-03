package com.cccccl.example.consumer;

import com.cccccl.crpc.proxy.ServiceProxyFactory;
import com.cccccl.example.common.model.User;
import com.cccccl.example.common.service.UserService;

public class EasyConsumerExample {
    public static void main(String[] args) {
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("cccccl");
        User newUser = userService.getUser(user);
        if (newUser != null) {
            System.out.println(newUser.getName());
        } else {
            System.out.println("user == null");
        }
    }
}
