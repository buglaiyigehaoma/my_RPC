package com.cccccl.crpc;

import com.cccccl.crpc.fault.retry.FixedIntervalRetryStrategy;
import com.cccccl.crpc.fault.retry.NoRetryStrategy;
import com.cccccl.crpc.fault.retry.RetryStrategy;
import com.cccccl.crpc.model.RpcResponse;
import org.junit.Test;

/**
 * 重试策略测试
 */
public class RetryStrategyTest {

    RetryStrategy retryStrategy = new FixedIntervalRetryStrategy();

    @Test
    public void doRetry() {
        try {
            RpcResponse rpcResponse = retryStrategy.doRetry(() -> {
                System.out.println("测试重试");
                throw new RuntimeException("模拟重试失败");
            });
            System.out.println(rpcResponse);
        } catch (Exception e) {
            System.out.println("重试多次失败");
            e.printStackTrace();
        }
    }
}
