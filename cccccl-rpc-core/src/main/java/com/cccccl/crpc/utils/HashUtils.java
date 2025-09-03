package com.cccccl.crpc.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * 哈希工具类：封装MD5哈希实现，确保哈希分布均匀
 */
/**
 * 哈希工具类：提供MD5等哈希算法实现，支持多类型输入，保证哈希分布均匀
 */
public class HashUtils {

    // -------------------------- 常量定义 --------------------------
    /** MD5哈希算法名称 */
    public static final String ALGORITHM_MD5 = "MD5";
    /** SHA-1哈希算法名称（预留扩展） */
    public static final String ALGORITHM_SHA1 = "SHA-1";

    // 初始化MD5消息摘要器（静态初始化，全局唯一，避免重复创建开销）
    private static final MessageDigest MD5_DIGEST;

    static {
        try {
            // 初始化MD5摘要器（JVM默认支持MD5，若极端环境不支持，直接抛出运行时异常）
            MD5_DIGEST = MessageDigest.getInstance(ALGORITHM_MD5);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("JVM不支持MD5哈希算法，无法初始化HashUtils", e);
        }
    }

    // -------------------------- 对外API --------------------------
    /**
     * 对字符串进行MD5哈希，返回64位整数（取128位MD5结果的前8字节，避免int溢出）
     * @param input 输入字符串（可为null，null时按空字符串处理）
     * @return 64位哈希值（范围：-9223372036854775808 ~ 9223372036854775807）
     */
    public static long md5Hash(String input) {
        // 处理null输入：转为空字符串
        String actualInput = Objects.isNull(input) ? "" : input;
        // 计算MD5哈希字节数组
        byte[] inputBytes = actualInput.getBytes();
        byte[] hashBytes = MD5_DIGEST.digest(inputBytes);
        // 将128位哈希字节数组转为64位整数（取前8字节，大端序）
        return bytesToLong(hashBytes);
    }

    /**
     * 对任意对象进行MD5哈希（先将对象转为字符串，再调用md5Hash(String)）
     * @param input 输入对象（可为null，null时按"null"字符串处理）
     * @return 64位哈希值
     */
    public static long md5Hash(Object input) {
        // 处理null对象：转为"null"字符串；非null对象：调用toString()
        String inputStr = Objects.isNull(input) ? "null" : input.toString();
        return md5Hash(inputStr);
    }

    // -------------------------- 内部辅助方法 --------------------------
    /**
     * 将MD5哈希字节数组（ 16 字节，128 位）转为64位整数（取前 8 字节）
     * @param hashBytes MD5哈希字节数组（长度必须为16，否则抛出异常）
     * @return 64位整数
     */
    private static long bytesToLong(byte[] hashBytes) {
        // 校验MD5哈希结果长度（MD5固定生成 16 字节，若长度不符，说明算法调用异常）
        if (hashBytes.length != 16) {
            throw new IllegalArgumentException("MD5哈希结果必须为16字节，实际长度：" + hashBytes.length);
        }

        // 大端序拼接前 8 字节（高位在前，低位在后）
        long hashValue = 0;
        for (int i = 0; i < 8; i++) {
            // 左移8位：为下一个字节腾出位置；& 0xFF：避免byte的符号位影响（转为无符号字节）
            hashValue = (hashValue << 8) | (hashBytes[i] & 0xFF);
        }
        return hashValue;
    }

    // -------------------------- 预留扩展：支持其他哈希算法（示例） --------------------------
    /**
     * 对字符串进行指定算法的哈希（预留扩展，如SHA-1）
     * @param input 输入字符串
     * @param algorithm 哈希算法（如ALGORITHM_SHA1）
     * @return 哈希字节数组
     */
    public static byte[] hashWithAlgorithm(String input, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            return digest.digest(Objects.isNull(input) ? "".getBytes() : input.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("不支持的哈希算法：" + algorithm, e);
        }
    }
}