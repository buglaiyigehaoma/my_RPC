package com.cccccl.crpc.registry;

import com.cccccl.crpc.model.ServiceMetaInfo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 注册中心服务本地缓存（支持多个服务）
 *
 */
public class RegistryServiceMultiCache {
    /**
     * 服务缓存
     */
    Map<String, List<ServiceMetaInfo>> serviceCache = new ConcurrentHashMap<>();

    /**
     * 写缓存
     *
     * @param serviceKey 服务键名
     * @param newServiceCache 更新后的缓存列表
     * @return
     */
    void writeCache(String serviceKey, List<ServiceMetaInfo> newServiceCache) {
        this.serviceCache.put(serviceKey, newServiceCache);
    }

    /**
     * 读缓存
     *
     * @param serviceKey
     * @return
     */
    List<ServiceMetaInfo> readCache(String serviceKey) {
        return this.serviceCache.get(serviceKey);
    }

    /**
     * 清空缓存
     */
    void clearCache(String serviceKey) {
        this.serviceCache.remove(serviceKey);
    }
//
//    public boolean containsCache(String serviceKey, String serviceNodeKey) {
//        Map<String, ServiceMetaInfo> metaInfoMap = this.serviceCache.get(serviceKey);
//        if (metaInfoMap == null) {
//            return false;
//        }
//        return metaInfoMap.containsKey(serviceNodeKey);
//    }
//
//    public boolean containsKey(String serviceKey) {
//        return serviceCache.containsKey(serviceKey);
//    }
}