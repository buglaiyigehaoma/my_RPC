package com.cccccl.crpc.proxy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.config.RpcConfig;
import com.cccccl.crpc.constant.RpcConstant;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.model.ServiceMetaInfo;
import com.cccccl.crpc.registry.Registry;
import com.cccccl.crpc.registry.RegistryFactory;
import com.cccccl.crpc.serializer.Serializer;
import com.cccccl.crpc.serializer.SerializerFactory;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 服务代理（JDK 动态代理）
 */
public class ServiceProxy_http implements InvocationHandler {

    /**
     * 调用代理
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 第一步：优先处理 Object 类的方法（必须放在最前面！）
        if (method.getDeclaringClass() == Object.class) {
            // 直接调用代理对象自身的默认实现（如 toString() 返回对象地址）
            return method.invoke(proxy, args);
        }

        // 指定序列化器
        final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());
//        JdkSerializer jdkSerializer = new JdkSerializer();

        // 构造请求
        String ServiceName = method.getDeclaringClass().getName();
        RpcRequest rpcRequest = RpcRequest.builder()
                .ServiceName(ServiceName)
                .MethodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args).build();
        // 序列化
        try {
            byte[] bodyBytes = serializer.serialize(rpcRequest);
            // 从注册中心获取服务提供者请求地址
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(ServiceName);
            serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
            List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
            if(CollUtil.isEmpty(serviceMetaInfoList)){
                throw new RuntimeException("暂无服务");
            }

            // 暂时先取第一个
            ServiceMetaInfo SelectServiceMetaInfo = serviceMetaInfoList.get(0);

            // 发送请求
            try (HttpResponse httpResponse = HttpRequest.post(SelectServiceMetaInfo.getServiceAddress())
                    .body(bodyBytes)
                    .execute()){
                byte[] result = httpResponse.bodyBytes();
                // 反序列化
                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
                return rpcResponse.getData();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
