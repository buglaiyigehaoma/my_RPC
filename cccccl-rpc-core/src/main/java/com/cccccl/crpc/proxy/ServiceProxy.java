package com.cccccl.crpc.proxy;

import cn.hutool.core.collection.CollUtil;
import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.config.RpcConfig;
import com.cccccl.crpc.constant.RpcConstant;
import com.cccccl.crpc.fault.retry.RetryStrategy;
import com.cccccl.crpc.fault.retry.RetryStrategyFactory;
import com.cccccl.crpc.fault.tolerant.TolerantStrategy;
import com.cccccl.crpc.fault.tolerant.TolerantStrategyFactory;
import com.cccccl.crpc.loadbalancer.LoadBalancer;
import com.cccccl.crpc.loadbalancer.LoadBalancerFactory;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.model.ServiceMetaInfo;
import com.cccccl.crpc.registry.Registry;
import com.cccccl.crpc.registry.RegistryFactory;
import com.cccccl.crpc.serializer.Serializer;
import com.cccccl.crpc.serializer.SerializerFactory;
import com.cccccl.crpc.server.tcp.VertxTcpClient;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 服务代理（JDK 动态代理）
 *
 */
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理
     *
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器
        final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());

        // 构造请求
        String ServiceName = method.getDeclaringClass().getName();
        RpcRequest rpcRequest = RpcRequest.builder()
                .ServiceName(ServiceName)
                .MethodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
        try {
            // 序列化
            byte[] bodyBytes = serializer.serialize(rpcRequest);
            // 从注册中心获取服务提供者请求地址
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(ServiceName);
            serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
           List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
           if (CollUtil.isEmpty(serviceMetaInfoList)) {
               throw new RuntimeException("暂无服务地址");
           }

//           ServiceMetaInfo selectedServiceMetaInfo = serviceMetaInfoList.get(0);
            // 负载均衡
            LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
           // 将调用方法名（请求路径）作为负载均衡请求参数
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("MethodName", rpcRequest.getMethodName());
            ServiceMetaInfo selectedServiceMetaInfo = loadBalancer.select(requestParams, serviceMetaInfoList);

            // 发送 PRC 请求
            // 使用重试机制
            RpcResponse rpcResponse = null;
            try {
                RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetryStrategy());
                rpcResponse = retryStrategy.doRetry(() ->
                        VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo)
                );
            } catch (Exception e) {
                Map<String, Object> requestTolerantParamMap = new HashMap<>();
                requestTolerantParamMap.put("rpcRequest", rpcRequest);
                requestTolerantParamMap.put("selectedServiceMetaInfo", selectedServiceMetaInfo);
                requestTolerantParamMap.put("serviceMetaInfoList", serviceMetaInfoList);
                // 容错机制
                TolerantStrategy tolerantStrategy = TolerantStrategyFactory.getInstance(rpcConfig.getTolerantStrategy());
                tolerantStrategy.doTolerant(requestTolerantParamMap, e);
            }
//            RpcResponse rpcResponse = VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo);
            return rpcResponse.getData();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
