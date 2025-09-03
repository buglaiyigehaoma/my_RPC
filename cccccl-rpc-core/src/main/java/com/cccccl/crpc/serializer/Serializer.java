package com.cccccl.crpc.serializer;

import java.io.IOError;
import java.io.IOException;

public interface Serializer {

    /**
     * 序列化
     * @param obj
     * @return
     * @param <T>
     */
    <T> byte[] serialize(T obj) throws IOException;

    /**
     * 反序列化
     * @param bytes
     * @param clazz
     * @return
     * @param <T>
     * @throws IOException
     */
    <T> T deserialize(byte[] bytes, Class<T> clazz) throws IOException;
}
