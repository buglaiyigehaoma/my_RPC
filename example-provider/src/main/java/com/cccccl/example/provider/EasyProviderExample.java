package com.cccccl.example.provider;

import com.cccccl.crpc.registry.LocalRegistry;
import com.cccccl.crpc.server.VertxHttpServer;
import com.cccccl.example.common.service.UserService;

public class EasyProviderExample {
    public static void main(String[] args) {

        // 注册服务
        LocalRegistry.register(UserService.class.getName(), UserServiceImpl.class);

        // 启动 http 服务
        VertxHttpServer vertxHttpServer = new VertxHttpServer();
        vertxHttpServer.doStart(8080);
    }
}
