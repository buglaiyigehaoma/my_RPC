package com.cccccl.crpc.server;

import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.registry.LocalRegistry;
import com.cccccl.crpc.serializer.Serializer;
import com.cccccl.crpc.serializer.SerializerFactory;
import io.vertx.core.Handler;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.http.HttpServerResponse;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * 请求处理器
 */
// 不同的 web 服务器对应的请求处理器实现方式也不同，
// 比如 Vert.x 中是通过实现 Handler<HttpServerRequest> 接口来自定义请求处理器的。
// 并且可以通过 request.bodyHandler 异步处理请求。
public class HttpServerHandler implements Handler<HttpServerRequest> {

    /**
     * 处理响应请求
     * @param request
     * @throws IOException
     */
    @Override
    public void handle(HttpServerRequest request) {
        // 1. 反序列化请求为对象，并从请求对象中获取参数
        // 2. 根据服务名称从本地注册器中获取对应的服务实现类
        // 3. 通过反射机制调用方法，获取结果
        // 4. 将结果进行封装和序列化，并写入响应中

        // 1. 反序列化请求为对象，并从请求对象中获取参数

        // 选择序列化器
//        final JdkSerializer serializer = new JdkSerializer();
        Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());
        // 记录日志
        System.out.println("received request: " + request.method() + " " + request.uri());

        // 异步处理 HTTP 请求
        Serializer finalSerializer = serializer;
        request.bodyHandler(body -> {
            byte[] bytes = body.getBytes();
            RpcRequest rpcRequest = null;
            // 1. 反序列化请求为对象，并从请求对象中获取参数
            try {
                rpcRequest = finalSerializer.deserialize(bytes, RpcRequest.class);
                System.out.println("+++++++++++++++:" + rpcRequest.getServiceName());
            } catch (IOException e) {
                e.printStackTrace();
            }

            // 构造响应对象
            RpcResponse rpcResponse = new RpcResponse();
            // 如果为 null 直接返回
            if (rpcRequest == null) {
                rpcResponse.setMessage("Rpc Request is null");
                doresponse(request, rpcResponse, finalSerializer);
                return;
            }
            try {
                // 获取要调用的服务实现类，使用反射调用
                Class<?> implClass = LocalRegistry.get(rpcRequest.getServiceName());
                Method method = implClass.getMethod(rpcRequest.getMethodName(), rpcRequest.getParameterTypes());

                // 替代 implClass.newInstance() 的正确写法
                Constructor<?> constructor = implClass.getDeclaredConstructor();
                constructor.setAccessible(true);
                Object instance = constructor.newInstance();

                Object result = method.invoke(instance, rpcRequest.getArgs());
//                Object result = method.invoke(implClass.newInstance(), rpcRequest.getArgs());
                // 封装返回结果
                rpcResponse.setData(result);
                rpcResponse.setDataType(method.getReturnType());
                rpcResponse.setMessage("ok");
            } catch (Exception e) {
                e.printStackTrace();
                rpcResponse.setMessage(e.getMessage());
                rpcResponse.setException(e);
            }
            // 响应
            doresponse(request, rpcResponse, finalSerializer);
        });
    }

    /**
     * 响应请求
     * @param request
     * @param response
     * @param serializer
     */
    private void doresponse(HttpServerRequest request, RpcResponse response, Serializer serializer) {
        HttpServerResponse httpServerResponse = request.response()
                .putHeader("Content-Type", "application/json");
        try {
            byte[] serialized = serializer.serialize(response);
            httpServerResponse.end(Buffer.buffer(serialized));
        } catch (IOException e) {
            e.printStackTrace();
            httpServerResponse.end(Buffer.buffer());
        }
    }
}
