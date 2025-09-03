package com.cccccl.crpc.server;

import io.vertx.core.Vertx;

public class VertxHttpServer implements HttpServer {
    @Override
    public void doStart(int port) {
        // 创建 vertx 实例
        Vertx vertx = Vertx.vertx();
        // 创建 http 服务器
        io.vertx.core.http.HttpServer httpServer = vertx.createHttpServer();
        // 监听端口并处理请求
        httpServer.requestHandler(new HttpServerHandler());
        // 启动 http 服务器并监听端口
        httpServer.listen(port, "127.0.0.1").onComplete(
                result -> {
                    if (result.succeeded()) {
                        System.out.println("http server started on port " + port);
                    } else {
                        System.out.println("http server failed to start on port " + port);
                    }
                }
        );
    }
}
