package com.cccccl.crpc.serializer;

import com.cccccl.crpc.spi.SpiLoader;

import java.util.HashMap;
import java.util.Map;

/**
 * 序列化器工厂（用于获取序列化器对象）
 *
 */
public class SerializerFactory {

    // 懒加载标识，默认未加载
    private static volatile boolean loaded = false;
    private static final Serializer DEFAULT_SERIALIZER = new JdkSerializer();

    public static Serializer getInstance(String key) {

//        try {
//            // 直接调用 SpiLoader，加载逻辑由 SpiLoader 内部处理
//            return SpiLoader.getInstance(Serializer.class, key);
//        } catch (Exception e) {
//            // 异常时返回默认实现
//            return DEFAULT_SERIALIZER;
//        }

        // 首次调用时加载 SPI（双重检查锁保证线程安全）
        if (!loaded) {
            synchronized (SerializerFactory.class) {
                if (!loaded) {
                    SpiLoader.load(Serializer.class);
                    loaded = true;
                }
            }
        }
        // 若 key 不存在，返回默认序列化器
        try {
            return SpiLoader.getInstance(Serializer.class, key);
        } catch (Exception e) {
            return DEFAULT_SERIALIZER;
        }
    }

//    static {
//        SpiLoader.load(Serializer.class);
//    }
//
//    /**
//     * 默认序列化器
//     */
//    private static final Serializer DEFAULT_SERIALIZER = new JdkSerializer();
//
//    /**
//     * 获取实例
//     *
//     * @param key
//     * @return
//     */
//    public static Serializer getInstance(String key) {
//        return SpiLoader.getInstance(Serializer.class, key);
//    }

}
