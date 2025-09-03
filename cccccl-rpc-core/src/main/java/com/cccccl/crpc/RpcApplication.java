package com.cccccl.crpc;

import com.cccccl.crpc.config.RegistryConfig;
import com.cccccl.crpc.config.RpcConfig;
import com.cccccl.crpc.constant.RpcConstant;
import com.cccccl.crpc.registry.Registry;
import com.cccccl.crpc.registry.RegistryFactory;
import com.cccccl.crpc.utils.ConfigUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * RPC 框架应用
 * 相当于 holder，存放项目全局用到的变量，使用双检锁单例模式实现
 */
@Slf4j
public class RpcApplication {
    private static volatile RpcConfig rpcConfig;

    /**
     * 框架初始化，支持传入自定义配置
     *
     * @param newRpcConfig
     */
    public static void init(RpcConfig newRpcConfig) {
        // 第一重检查：未加锁，快速判断（已初始化则直接返回）
        if (rpcConfig != null) {
            throw new IllegalStateException("RpcConfig 已初始化，请勿重复调用");
        }

        synchronized (RpcApplication.class) {
            // 第二重检查：加锁后再判断（防止多线程并发时，前序线程已初始化完成）
            if (rpcConfig != null) {
                throw new IllegalStateException("RpcConfig 已初始化，请勿重复调用");
            }
            // 锁内只做“必须同步的核心操作”：赋值配置
            rpcConfig = newRpcConfig;
            log.info("RpcApplication init, rpcConfig = {}", newRpcConfig.toString()); // 日志可保留（轻量）
        }

        // 锁外执行后续初始化（无需同步，因为 rpcConfig 已非 null，其他线程会在第一重检查处返回）
        RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
        Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
        registry.init(registryConfig); // 耗时操作移到锁外，减少锁持有时间
        log.info("registry init, config = {}", registryConfig);

        // 锁外添加 shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(registry::destroy));

    }

    public static void init() {
        synchronized (RpcApplication.class) {
            RpcConfig newRpcConfig;
            try {
                newRpcConfig = ConfigUtils.loadConfig(RpcConfig.class, RpcConstant.DEFAULT_CONFIG_PREFIX);
            } catch (Exception e) {
                // 配置加载失败，使用默认值
                newRpcConfig = new RpcConfig();
            }
            init(newRpcConfig);
        }
    }

    /**
     * 懒加载，加载配置文件
     * @return
     */
    public static RpcConfig getRpcConfig() {
        if (rpcConfig == null) {
            synchronized (RpcApplication.class) {
                if (rpcConfig == null) {
                    init();
                }
            }
        }
        return rpcConfig;
    }
}
