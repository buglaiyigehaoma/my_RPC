package com.cccccl.crpc.loadbalancer;

import com.cccccl.crpc.model.ServiceMetaInfo;
import com.cccccl.crpc.utils.HashUtils;
import lombok.extern.slf4j.Slf4j;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

/**
 * 优化版一致性哈希负载均衡器
 * 核心改进：均匀哈希、性能优化、线程安全、服务变更适配、可配置
 */
@Slf4j
public class ConsistentHashLoadBalancer implements LoadBalancer {

    /**
     * 线程安全的有序哈希环（key：虚拟节点哈希值，value：对应的服务元信息）
     */
    private final ConcurrentSkipListMap<Long, ServiceMetaInfo> virtualNodeRing = new ConcurrentSkipListMap<>();

    /**
     * 虚拟节点数量（可配置）
     */
    private final int virtualNodeNum;

    /**
     * 当前可用服务列表（用于判断服务是否变更）
     */
    private List<ServiceMetaInfo> currentServiceList;

    /**
     * 构造方法：指定虚拟节点数量
     * @param virtualNodeNum 虚拟节点数量（建议：服务数少则设大，服务数多则设小）
     */
    public ConsistentHashLoadBalancer(int virtualNodeNum) {
        if (virtualNodeNum <= 0) {
            throw new IllegalArgumentException("虚拟节点数量必须大于0");
        }
        this.virtualNodeNum = virtualNodeNum;
        log.info("初始化一致性哈希负载均衡器，虚拟节点数量：{}", virtualNodeNum);
    }

    /**
     * 构造方法：默认虚拟节点数量（100）
     */
    public ConsistentHashLoadBalancer() {
        this(100);
    }

    /**
     * 设置可用服务列表（服务变更时调用，触发哈希环更新）
     * @param serviceMetaInfoList 最新可用服务列表
     */
    public void setServiceMetaInfoList(List<ServiceMetaInfo> serviceMetaInfoList) {
        // 1. 过滤无效服务（host为空、port非法的服务）
        List<ServiceMetaInfo> validServiceList = filterValidServices(serviceMetaInfoList);
        if (validServiceList.isEmpty()) {
            log.warn("可用服务列表为空，清空哈希环");
            virtualNodeRing.clear();
            currentServiceList = validServiceList;
            return;
        }

        // 2. 判断服务列表是否变更（避免无意义的哈希环重建）
        if (isServiceListSame(validServiceList, currentServiceList)) {
            log.debug("服务列表无变更，无需更新哈希环");
            return;
        }

        // 3. 重建哈希环（先清空旧环，再添加新节点）
        rebuildVirtualNodeRing(validServiceList);
        currentServiceList = validServiceList;
        log.info("哈希环重建完成，有效服务数：{}，虚拟节点总数：{}",
                validServiceList.size(), virtualNodeRing.size());
    }

    /**
     * 负载均衡核心逻辑：根据请求参数选择服务
     * @param requestParams 请求参数（用于生成哈希值，绑定固定服务）
     * @param serviceMetaInfoList 可用服务列表（兼容原有接口，实际优先用set的列表）
     * @return 选中的服务元信息（null表示无可用服务）
     */
    @Override
    public ServiceMetaInfo select(Map<String, Object> requestParams, List<ServiceMetaInfo> serviceMetaInfoList) {
        // 兼容原有接口：若外部传入服务列表，先更新本地列表（优先保证服务最新）
        if (serviceMetaInfoList != null && !serviceMetaInfoList.isEmpty()) {
            setServiceMetaInfoList(serviceMetaInfoList);
        }

        // 检查哈希环是否为空，因为在 setServiceMetaInfoList 里面校验了 serviceMetaInfoList，如果请求服务地址都不合理，就可能为空
        if (virtualNodeRing.isEmpty()) {
            log.warn("哈希环为空，无可用服务");
            return null;
        }

        // 1. 生成请求参数的哈希值（用请求参数的toString做key，确保相同请求选到相同服务）
        String requestKey = requestParams.toString();
        long requestHash = HashUtils.md5Hash(requestKey);
        log.debug("请求参数：{}，对应的哈希值：{}", requestKey, requestHash);

        // 2. 在哈希环中查找：大于等于请求哈希值的第一个虚拟节点（顺时针查找）
        Map.Entry<Long, ServiceMetaInfo> selectedEntry = virtualNodeRing.ceilingEntry(requestHash);
        // 3. 若没有找到（请求哈希值大于所有虚拟节点哈希值），取哈希环的第一个节点（环形结构）
        if (selectedEntry == null) {
            selectedEntry = virtualNodeRing.firstEntry();
            log.debug("请求哈希值超出最大虚拟节点哈希值，选择哈希环首个节点：{}", selectedEntry.getKey());
        }

        ServiceMetaInfo selectedService = selectedEntry.getValue();
        log.debug("选中的服务：{}，对应的虚拟节点哈希值：{}",
                selectedService.getServiceAddress(), selectedEntry.getKey());
        return selectedService;
    }

    /**
     * 过滤无效服务（host为空、port不在有效范围的服务）
     */
    private List<ServiceMetaInfo> filterValidServices(List<ServiceMetaInfo> serviceMetaInfoList) {
        if (serviceMetaInfoList == null) {
            return List.of();
        }
        return serviceMetaInfoList.stream()
                .filter(Objects::nonNull)
                .filter(service -> {
                    // 校验host非空、port在1-65535之间
                    boolean validHost = service.getServiceHost() != null && !service.getServiceHost().trim().isEmpty();
                    boolean validPort = service.getServicePort() > 0 && service.getServicePort() <= 65535;
                    if (!validHost || !validPort) {
                        log.warn("过滤无效服务：{}（host为空或port非法）", service);
                    }
                    return validHost && validPort;
                })
                .collect(Collectors.toList());
    }

    /**
     * 判断两个服务列表是否相同（避免重复重建哈希环）
     */
    private boolean isServiceListSame(List<ServiceMetaInfo> newList, List<ServiceMetaInfo> oldList) {
        if (newList == oldList) {
            return true;
        }
        if (newList == null || oldList == null) {
            return false;
        }
        if (newList.size() != oldList.size()) {
            return false;
        }
        // 比较服务唯一标识（host:port）是否完全一致
        List<String> newServiceIds = newList.stream().map(this::getServiceUniqueId).collect(Collectors.toSet()).stream().toList();
        List<String> oldServiceIds = oldList.stream().map(this::getServiceUniqueId).collect(Collectors.toSet()).stream().toList();
        return newServiceIds.containsAll(oldServiceIds) && oldServiceIds.containsAll(newServiceIds);
    }

    /**
     * 重建虚拟节点哈希环
     */
    private void rebuildVirtualNodeRing(List<ServiceMetaInfo> validServiceList) {
        // 清空旧环（避免残留无效节点）
        virtualNodeRing.clear();

        // 遍历每个有效服务，创建虚拟节点并加入哈希环
        for (ServiceMetaInfo service : validServiceList) {
            String serviceUniqueId = getServiceUniqueId(service);
            // 创建virtualNodeNum个虚拟节点
            for (int i = 0; i < virtualNodeNum; i++) {
                // 虚拟节点key：服务唯一标识 + 虚拟节点索引（确保唯一性）
                String virtualNodeKey = serviceUniqueId + "_virtual_" + i;
                // 计算虚拟节点的哈希值
                long virtualNodeHash = HashUtils.md5Hash(virtualNodeKey);
                // 将虚拟节点加入哈希环（若哈希值碰撞，后加入的会覆盖前一个，概率极低）
                virtualNodeRing.put(virtualNodeHash, service);
                log.trace("添加虚拟节点：{}，哈希值：{}，对应服务：{}",
                        virtualNodeKey, virtualNodeHash, serviceUniqueId);
            }
        }
    }

    /**
     * 获取服务的唯一标识（host:port）
     */
    private String getServiceUniqueId(ServiceMetaInfo service) {
        return service.getServiceHost() + ":" + service.getServicePort();
    }
}