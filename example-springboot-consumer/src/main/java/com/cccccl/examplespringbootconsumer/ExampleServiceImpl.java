package com.cccccl.examplespringbootconsumer;

import com.cccccl.ccccclrpcspringbootstarter.annotation.RpcReference;
import com.cccccl.example.common.model.User;
import com.cccccl.example.common.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class ExampleServiceImpl {

    @RpcReference
    private UserService userService;

    public void test() {
        User user = new User();
        user.setName("cccccl");
        User resultUser = userService.getUser(user);
        System.out.println(resultUser.getName());
    }

}
