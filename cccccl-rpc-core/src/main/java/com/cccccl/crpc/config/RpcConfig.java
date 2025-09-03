package com.cccccl.crpc.config;

import com.cccccl.crpc.fault.retry.RetryStrategyKeys;
import com.cccccl.crpc.fault.tolerant.TolerantStrategyKeys;
import com.cccccl.crpc.loadbalancer.LoadBalancerKeys;
import com.cccccl.crpc.serializer.SerializerKeys;
import lombok.Data;

/**
 * Rpc 框架配置
 */
@Data
public class RpcConfig {
    /**
     * 名称
     */
    private String name = "cccccl-rpc";

    /**
     * 版本号
     */
    private String version = "1.0";

    /**
     * 服务器主机
     */
    private String serverHost = "127.0.0.1";

    /**
     * 服务器端口
     */
    private Integer serverPort = 8080;

    /**
     * 模拟调用
     */
    private boolean mock = true;

    /**
     * 序列化器
     */
    private String serializer = SerializerKeys.HESSIAN;

    /**
     * 注册中心配置
     */
    private RegistryConfig registryConfig = new RegistryConfig();

    /**
     * 负载均衡器
     */
    private String loadBalancer = LoadBalancerKeys.ROUND_ROBIN;

    /**
     * 重试策略
     */
    private String retryStrategy = RetryStrategyKeys.FIXED_INTERVAL;

    /**
     * 容错策略
     */
    private String tolerantStrategy = TolerantStrategyKeys.FAIL_FAST;
}
