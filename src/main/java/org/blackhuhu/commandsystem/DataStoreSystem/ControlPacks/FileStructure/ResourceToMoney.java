package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FileStructure;

import java.util.Map;
import java.util.Set;

public record ResourceToMoney(
        Map<String, Integer> resourceToMoney
) {
    public static ResourceToMoney empty() {
        return new ResourceToMoney(Map.of());
    }

    public static ResourceToMoney of(Map<String, Integer> resourceToMoney) {
        return new ResourceToMoney(resourceToMoney);
    }

    // 便捷方法：创建单个资源到货币的映射
    public static ResourceToMoney of(String resource, int money) {
        return new ResourceToMoney(Map.of(resource, money));
    }

    public boolean isEmpty() {
        return resourceToMoney == null || resourceToMoney.isEmpty();
    }

    // 获取资源对应的货币值，如果不存在返回0
    public int getValue(String resource) {
        return resourceToMoney.getOrDefault(resource, 0);
    }

    // 检查是否包含特定资源
    public boolean containsResource(String resource) {
        return resourceToMoney.containsKey(resource);
    }

    // 获取所有资源类型
    public Set<String> getResources() {
        return resourceToMoney.keySet();
    }

    // 获取总货币值（所有资源价值的总和）
    public int getTotalValue() {
        return resourceToMoney.values().stream().mapToInt(Integer::intValue).sum();
    }
}
