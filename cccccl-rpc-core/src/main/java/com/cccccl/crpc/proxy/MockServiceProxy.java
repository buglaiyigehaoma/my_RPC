package com.cccccl.crpc.proxy;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * mock 服务代理（JDK 动态代理）
 */
@Slf4j
public class MockServiceProxy implements InvocationHandler {
    /**
     * 调用代理
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Class<?> returnType = method.getReturnType();
        log.info("mock invoke {}", method.getName());
//        log.info("MockServiceProxy returnType: " + returnType);
        return getDefaultObject(returnType);
    }

    private Object getDefaultObject(Class<?> returnType) {
        // 基本类型
        if(returnType.isPrimitive()) {
            if(returnType == boolean.class) {
                return false;
            } else if(returnType == byte.class) {
                return 0;
            } else if(returnType == int.class) {
                return 0;
            } else if(returnType == long.class) {
                return 0L;
            } else if(returnType == float.class) {
                return 0F;
            } else if(returnType == double.class) {
                return 0D;
            }
        }
        // 对象类型
        return null;
    }
}
