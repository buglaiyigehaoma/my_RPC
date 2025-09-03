package com.cccccl.example.provider;

import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.bootstrap.ProviderBootstrap;
import com.cccccl.crpc.config.RegistryConfig;
import com.cccccl.crpc.config.RpcConfig;
import com.cccccl.crpc.model.ServiceMetaInfo;
import com.cccccl.crpc.model.ServiceRegisterInfo;
import com.cccccl.crpc.registry.LocalRegistry;
import com.cccccl.crpc.registry.Registry;
import com.cccccl.crpc.registry.RegistryFactory;
import com.cccccl.crpc.server.HttpServer;
import com.cccccl.crpc.server.VertxHttpServer;
import com.cccccl.crpc.server.tcp.VertxTcpServer;
import com.cccccl.example.common.service.UserService;

import java.util.ArrayList;
import java.util.List;

/**
 * 简易服务提供者示例
 */
public class ProviderExample {
    public static void main(String[] args) {
        List<ServiceRegisterInfo<?>> serviceRegisterInfoList = new ArrayList<>();
        ServiceRegisterInfo<UserService> serviceRegisterInfo = new ServiceRegisterInfo<>(UserService.class.getName(), UserServiceImpl.class);
        serviceRegisterInfoList.add(serviceRegisterInfo);
        ProviderBootstrap.init(serviceRegisterInfoList);
        // RPC 框架初始化
//        初始化操作（可能耗时）在程序启动阶段就完成，而不是等到第一次使用配置时才执行。
//        避免在业务逻辑执行过程中突然触发初始化，导致首次操作的响应时间变长（性能波动）。
//        显式调用 init() 可以将初始化固定在启动阶段（如 main 方法的开头），让性能波动发生在程序启动期，而非运行期。
//        RpcApplication.init();
//        // 注册服务
//        String serviceName = UserService.class.getName();
//        LocalRegistry.register(serviceName, UserServiceImpl.class);
//
//        // 注册服务到注册中心
//        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
//        RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
//        Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
//        ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
//        serviceMetaInfo.setServiceName(serviceName);
//        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
//        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
//        try {
//            registry.register(serviceMetaInfo);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        // 启动 TCP 服务
//        VertxTcpServer vertxTcpServer = new VertxTcpServer();
//        vertxTcpServer.doStart(8080);
//        HttpServer httpServer = new VertxHttpServer();
//        httpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
    }
}
