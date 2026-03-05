package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FileStructure;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public record Members(
        Set<String> Members
) {
    public static Members empty() {
        return new Members(Set.of());
    }

    public static Members of(Set<String> members) {
        return new Members(members);
    }

    // 便捷方法：从可变集合创建
    public static Members of(Collection<String> members) {
        return new Members(Set.copyOf(members));
    }

    // 便捷方法：从数组创建
    public static Members of(String... members) {
        return new Members(Set.of(members));
    }

    // 便捷方法：创建单个成员的集合
    public static Members of(String member) {
        return new Members(Set.of(member));
    }

    public boolean isEmpty() {
        return Members == null || Members.isEmpty();
    }

    // 获取成员数量
    public int size() {
        return Members != null ? Members.size() : 0;
    }

    // 检查是否包含特定成员
    public boolean contains(String member) {
        return Members != null && Members.contains(member);
    }

    // 检查是否包含所有指定成员
    public boolean containsAll(Collection<String> members) {
        return Members != null && Members.containsAll(members);
    }

    // 获取成员集合的不可变视图
    public Set<String> getMembers() {
        return Members != null ? Set.copyOf(Members) : Set.of();
    }

    // 添加成员（返回新实例）
    public Members add(String member) {
        if (Members == null) {
            return new Members(Set.of(member));
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.add(member);
        return new Members(Set.copyOf(newMembers));
    }

    // 添加多个成员（返回新实例）
    public Members addAll(Collection<String> members) {
        if (Members == null) {
            return new Members(Set.copyOf(members));
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.addAll(members);
        return new Members(Set.copyOf(newMembers));
    }

    // 移除成员（返回新实例）
    public Members remove(String member) {
        if (Members == null || !Members.contains(member)) {
            return this;
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.remove(member);
        return new Members(Set.copyOf(newMembers));
    }

    // 移除多个成员（返回新实例）
    public Members removeAll(Collection<String> members) {
        if (Members == null) {
            return this;
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.removeAll(members);
        return new Members(Set.copyOf(newMembers));
    }

    // 保留指定成员（返回新实例）
    public Members retainAll(Collection<String> members) {
        if (Members == null) {
            return this;
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.retainAll(members);
        return new Members(Set.copyOf(newMembers));
    }

    // 创建并集（返回新实例）
    public Members union(Members other) {
        if (other == null || other.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return other;
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.addAll(other.Members);
        return new Members(Set.copyOf(newMembers));
    }

    // 创建交集（返回新实例）
    public Members intersection(Members other) {
        if (other == null || other.isEmpty() || isEmpty()) {
            return empty();
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.retainAll(other.Members);
        return new Members(Set.copyOf(newMembers));
    }

    // 创建差集（返回新实例）
    public Members difference(Members other) {
        if (other == null || other.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return empty();
        }
        Set<String> newMembers = new HashSet<>(Members);
        newMembers.removeAll(other.Members);
        return new Members(Set.copyOf(newMembers));
    }
}