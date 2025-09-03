package com.cccccl.crpc.proxy;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.serializer.JDKSerializer;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * 服务代理（JDK 动态代理）
 */
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器
        JDKSerializer jdkSerializer = new JDKSerializer();

        // 构造请求
        RpcRequest rpcRequest = new RpcRequest().builder()
                .ServiceName(method.getDeclaringClass().getName())
                .MethodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args).build();
        // 序列化
        try {
            byte[] bodyBytes = jdkSerializer.serialize(rpcRequest);
            // 发送请求
            // TODO 这里请求地址被硬编码了，需要使用注册中心和服务发现机制解决
            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080")
                    .body(bodyBytes)
                    .execute()){
                byte[] result = httpResponse.bodyBytes();
                // 反序列化
                RpcResponse rpcResponse = jdkSerializer.deserialize(result, RpcResponse.class);
                return rpcResponse.getData();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
