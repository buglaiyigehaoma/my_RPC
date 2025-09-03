package com.cccccl.crpc.server.tcp;

import cn.hutool.core.util.IdUtil;
import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.model.ServiceMetaInfo;
import com.cccccl.crpc.protocol.*;
import com.cccccl.crpc.server.tcp.TcpBufferHandlerWrapper;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetSocket;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Vertx TCP 请求客户端
 */
public class VertxTcpClient {

    /**
     * 发送请求
     *
     * @param rpcRequest
     * @param serviceMetaInfo
     * @return
     * @throws InterruptedException
     * @throws ExecutionException
     */
    public static RpcResponse doRequest(RpcRequest rpcRequest, ServiceMetaInfo serviceMetaInfo) throws InterruptedException, ExecutionException {
        // 发送 TCP 请求
        Vertx vertx = Vertx.vertx();
        NetClient netClient = vertx.createNetClient();
        CompletableFuture<RpcResponse> responseFuture = new CompletableFuture<>();
        // connect 是异步方法，调用后立即返回，连接结果通过 Handler<AsyncResult<NetSocket>> 回调通知；
        netClient.connect(serviceMetaInfo.getServicePort(), serviceMetaInfo.getServiceHost(),
                result -> {
                    // 进行测试时，发现并没有出现效果，这是因为重试策略依赖于捕获异常来触发重试，
                    // 所以在测试时，代码仅仅只是打印了错误信息而没有抛出异常，
                    // 所以重试策略是失效的。所以解决方案是在连接失败时抛出异常，让重试策略捕获到它并触发重试
                    if (!result.succeeded()) {
                        System.err.println("Failed to connect to TCP server");
                        responseFuture.completeExceptionally(new RuntimeException("Failed to connect to TCP server"));
                        return;
                    }
                    // 获取成功建立连接后的套接字
                    NetSocket socket = result.result();
                    // 后续的“消息构造→发送→接收响应”逻辑都在这个回调内
                    // 发送数据
                    // 构造消息
                    ProtocolMessage<RpcRequest> protocolMessage = new ProtocolMessage<>();
                    ProtocolMessage.Header header = new ProtocolMessage.Header();
                    header.setMagic(ProtocolConstant.PROTOCOL_MAGIC);
                    header.setVersion(ProtocolConstant.PROTOCOL_VERSION);
                    header.setSerializer((byte) ProtocolMessageSerializerEnum.getEnumByValue(RpcApplication.getRpcConfig().getSerializer()).getKey());
                    header.setType((byte) ProtocolMessageTypeEnum.REQUEST.getKey());
                    // 生成全局请求 ID
                    // 请求 ID 的关键意义：客户端可能并发发送多个请求，服务端返回响应时会复用这个requestId，客户端靠它匹配 “哪个响应对应哪个请求”
                    header.setRequestId(IdUtil.getSnowflakeNextId());
                    // 序列化之后再填充 数据长度
                    protocolMessage.setHeader(header);
                    protocolMessage.setBody(rpcRequest);

                    // 编码请求
                    try {
                        Buffer encodeBuffer = ProtocolMessageEncoder.encode(protocolMessage);
                        socket.write(encodeBuffer);
                    } catch (IOException e) {
                        throw new RuntimeException("协议消息编码错误");
                    }

                    // 接收响应
                    TcpBufferHandlerWrapper bufferHandlerWrapper = new TcpBufferHandlerWrapper(
                            buffer -> {
                                try {
                                    ProtocolMessage<RpcResponse> rpcResponseProtocolMessage =
                                            (ProtocolMessage<RpcResponse>) ProtocolMessageDecoder.decode(buffer);
                                    responseFuture.complete(rpcResponseProtocolMessage.getBody());
                                } catch (IOException e) {
                                    throw new RuntimeException("协议消息解码错误");
                                }
                            }
                    );
                    // 给Socket注册处理器：收到的所有字节流，先经过装饰器处理
                    socket.handler(bufferHandlerWrapper);

                });
        // 阻塞等待响应结果（直到responseFuture.complete被调用）
        RpcResponse rpcResponse = responseFuture.get();
        // 记得关闭连接
        netClient.close();
        return rpcResponse;
    }
}
