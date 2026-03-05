package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FileStructure;

import java.util.*;

public record Lang(
        Map<String, String> Lang // 前一个为文件路径，后一个为文件名
) {
    public static Lang empty() {
        return new Lang(Map.of("",""));
    }

    public static Lang of(Map<String, String> lang) {
        return new Lang(lang);
    }

    // 便捷方法：从可变集合创建
    public static Lang of(Collection<Map.Entry<String, String>> entries) {
        return new Lang(Map.copyOf(entries.stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))));
    }

    // 便捷方法：从数组创建（键值对交替）
    public static Lang of(String... keyValuePairs) {
        if (keyValuePairs.length % 2 != 0) {
            throw new IllegalArgumentException("参数必须是偶数个，表示键值对");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            map.put(keyValuePairs[i], keyValuePairs[i + 1]);
        }
        return new Lang(Map.copyOf(map));
    }

    // 便捷方法：创建单个语言映射
    public static Lang of(String fileName, String filePath) {
        return new Lang(Map.of(fileName, filePath));
    }

    public boolean isEmpty() {
        return Lang == null || Lang.isEmpty();
    }

    // 获取语言映射数量
    public int size() {
        return Lang != null ? Lang.size() : 0;
    }

    // 获取指定文件名的路径，如果不存在返回空字符串
    public String getFilePath(String fileName) {
        return Lang != null ? Lang.getOrDefault(fileName, "") : "";
    }

    // 检查是否包含特定文件名
    public boolean containsFileName(String fileName) {
        return Lang != null && Lang.containsKey(fileName);
    }

    // 检查是否包含特定文件路径
    public boolean containsFilePath(String filePath) {
        return Lang != null && Lang.containsValue(filePath);
    }

    // 获取所有文件名
    public Set<String> getFileNames() {
        return Lang != null ? Lang.keySet() : Set.of();
    }

    // 获取所有文件路径
    public Collection<String> getFilePaths() {
        return Lang != null ? Lang.values() : List.of();
    }

    // 添加语言映射（返回新实例）
    public Lang addMapping(String fileName, String filePath) {
        if (Lang == null) {
            return new Lang(Map.of(fileName, filePath));
        }
        Map<String, String> newMap = new HashMap<>(Lang);
        newMap.put(fileName, filePath);
        return new Lang(Map.copyOf(newMap));
    }

    // 添加多个语言映射（返回新实例）
    public Lang addAll(Map<String, String> mappings) {
        if (Lang == null) {
            return new Lang(Map.copyOf(mappings));
        }
        Map<String, String> newMap = new HashMap<>(Lang);
        newMap.putAll(mappings);
        return new Lang(Map.copyOf(newMap));
    }

    // 移除语言映射（返回新实例）
    public Lang removeMapping(String fileName) {
        if (Lang == null || !Lang.containsKey(fileName)) {
            return this;
        }
        Map<String, String> newMap = new HashMap<>(Lang);
        newMap.remove(fileName);
        return new Lang(Map.copyOf(newMap));
    }

    // 根据文件路径查找文件名
    public Set<String> findFileNamesByPath(String filePath) {
        if (Lang == null) {
            return Set.of();
        }
        return Lang.entrySet().stream()
                .filter(entry -> filePath.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toSet());
    }

    // 过滤语言映射（返回新实例）
    public Lang filter(java.util.function.Predicate<Map.Entry<String, String>> predicate) {
        if (Lang == null) {
            return this;
        }
        Map<String, String> filtered = Lang.entrySet().stream()
                .filter(predicate)
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return new Lang(Map.copyOf(filtered));
    }

    // 过滤包含特定路径关键字的映射（返回新实例）
    public Lang filterByPathContains(String pathKeyword) {
        return filter(entry -> entry.getValue().contains(pathKeyword));
    }

    // 过滤包含特定文件名关键字的映射（返回新实例）
    public Lang filterByNameContains(String nameKeyword) {
        return filter(entry -> entry.getKey().contains(nameKeyword));
    }



    // 转换为条目集合
    public Set<Map.Entry<String, String>> entries() {
        return Lang != null ? Set.copyOf(Lang.entrySet()) : Set.of();
    }
}
