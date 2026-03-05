package org.blackhuhu.commandsystem.Util.DataUtil;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ListMapping<T> implements Iterable<T> {

    // O(1) 查找
    private final Map<String, T> components = new HashMap<>();

    // 控制渲染顺序
    private final List<String> renderOrder = new ArrayList<>();

    /* ========================
       基础操作
       ======================== */

    // 添加到末尾（默认行为）
    public void add(@NotNull String id, @NotNull T component) {
        if (!components.containsKey(id)) renderOrder.add(id);
        components.put(id, component);
    }

    // 插入到指定位置
    public void addAt(int index, @NotNull String id, @NotNull T component) {
        components.put(id, component);
        renderOrder.add(index, id);
    }

    // 获取
    public T get(@NotNull String id) {
        return components.get(id);
    }

    public T get(int index) {
        String id = renderOrder.get(index);
        return components.get(id);
    }

    // 删除
    public T remove(@NotNull String id) {
        T removed = components.remove(id);
        if (removed != null) {
            renderOrder.remove(id);
        }
        return removed;
    }

    // 按 index 删除
    public T remove(int index) {
        String id = renderOrder.remove(index);
        return components.remove(id);
    }

    /* ========================
       排序操作（核心能力）
       ======================== */

    // 移动组件到新位置
    public void move(@NotNull String id, int newIndex) {
        if (!components.containsKey(id)) return;
        renderOrder.remove(id);
        renderOrder.add(newIndex, id);
    }

    // 交换两个组件位置
    public void swap(@NotNull String id1, @NotNull String id2) {
        int i1 = renderOrder.indexOf(id1);
        int i2 = renderOrder.indexOf(id2);

        if (i1 == -1 || i2 == -1) {
            throw new IllegalArgumentException("Component not found");
        }

        Collections.swap(renderOrder, i1, i2);
    }

    /* ========================
       状态信息
       ======================== */

    public boolean contains(String id) {
        return components.containsKey(id);
    }

    public int size() {
        return renderOrder.size();
    }

    public void clear() {
        components.clear();
        renderOrder.clear();
    }

    public List<String> getRenderOrder() {
        return Collections.unmodifiableList(renderOrder);
    }

    public Map<String, T> getComponentMap() {
        return Collections.unmodifiableMap(components);
    }

    /* ========================
       渲染遍历（顺序保证）
       ======================== */

    @Override
    public @NotNull Iterator<T> iterator() {
        return new Iterator<>() {
            private final Iterator<String> idIterator = renderOrder.iterator();

            @Override
            public boolean hasNext() {
                return idIterator.hasNext();
            }

            @Override
            public T next() {
                return components.get(idIterator.next());
            }
        };
    }
}