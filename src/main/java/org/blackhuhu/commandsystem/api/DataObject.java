package org.blackhuhu.commandsystem.api;

import org.blackhuhu.commandsystem.api.data.DataType;
import org.blackhuhu.commandsystem.api.data.DataValue;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * 跨模块传递的不可变字段快照。字段名区分大小写，非空且唯一。
 * 允许在不同线程共享。构建和解包时关联本端已发布的 Java 类型索引，索引本身不参与传输。
 * 枚举字段无需解码。路径读取只展开途经的子对象，取得末级 DataValue 无需解码其内容。
 * 调用来源、会话权限和运行时对象由宿主上下文提供。
 *
 * <p>单字段读写和删除方法的 key 均为点分路径。例如 {@code position.x} 指向
 * position 子对象中的 x。路径中用 {@code \.} 表示字段名中的点，用 {@code \\}
 * 表示反斜杠。Java 字符串 {@code "position\\.x"} 表示单个名为 position.x 的字段。
 * 空段、未知转义、末尾孤立反斜杠和超限路径均抛出 IllegalArgumentException。
 * 只穿过子对象。中途遇到标量、显式空值或列表时抛出 IllegalArgumentException，
 * 不自动替换已有值。数字段按字段名处理。Map 原始键、增量字段和协议字段不解析路径。
 *
 * <p>所有修改操作均返回快照。内容或顺序发生变化时产生新的修订标识，
 * 未改变的字段复用原 DataValue。对象、列表不可变，外部可变输入在写入时隔离。
 * 业务字段中的显式空值、字段缺失、增量删除三者互相独立。
 */
public interface DataObject {
    /** 快照标识，网络往返保持不变。仅用于匹配基线，不能用作权限凭证或比较时间先后。 */
    UUID revision();

    /** 返回当前层的只读字段表，保留原始字段名与插入顺序。 */
    Map<String, DataValue> values();

    /** 路径任一段缺失时返回 empty。末级显式空值由专用类型的 DataValue 表示。 */
    Optional<DataValue> get(String key);

    /**
     * 读取指定 Java 类型的值。可变值每次返回独立副本。
     * @throws NoSuchElementException 字段缺失
     * @throws IllegalArgumentException 显式空值、缺少转换器、类型不符或内容损坏
     */
    <J> J get(String key, Class<J> expectedType);

    /** 以下快捷读取方法沿用带类型 get 的错误规则。 */
    String getString(String key);

    /** 只接受整数，不截断浮点数。超出 int 范围时抛出 ArithmeticException。 */
    int getInt(String key);

    long getLong(String key);

    double getDouble(String key);

    boolean getBoolean(String key);

    DataObject getObject(String key);

    /** 保留元素顺序和各自类型，访问列表本身不要求解码所有元素。 */
    List<DataValue> getList(String key);

    /** 创建缺失的中间对象，替换或追加末级字段。仅重建沿途对象，保留兄弟字段。 */
    DataObject with(String key, Object value);

    /** 指定完整类型键与版本，适用于同一 Java 类型对应多种表示的情况。 */
    DataObject with(String key, DataType type, Object value);

    /** 删除末级字段，保留清空后的父对象。路径不存在时保留原快照。 */
    DataObject without(String key);

    /**
     * 浅合并。后者同名字段整体覆盖原值，显式空值也覆盖。新增字段按后者的顺序追加。
     * 嵌套对象和列表也按整个字段替换，不隐式拼接或删除。
     */
    DataObject merge(DataObject overrides);

    /**
     * 返回可直接走普通对象传输的增量。baseRevision 和 targetRevision 是 UUID 字符串，
     * set 是新增或替换的字段对象，remove 是删除键列表。仅当上述操作无法还原
     * 目标顺序时，附上完整的 order 键列表。这些键只属于增量外层，业务键同名也不冲突。
     * 共享同一 DataValue 的字段直接跳过，其他字段按类型和内容比较，无需解码业务值。
     */
    DataObject diff(DataObject target);

    /**
     * 原子应用增量并保留目标修订标识。未提及的字段保持原值，set 中的空值不是删除。
     * @throws IllegalStateException 基线不匹配，调用方需重新同步
     * @throws IllegalArgumentException 增量结构错误、键冲突、重复删除、删除不存在的键或顺序非法
     */
    DataObject apply(DataObject delta);

    /** 复制字段引用到独立构建器，保留原顺序。 */
    Builder toBuilder();

    /**
     * 仅供构建线程使用。单字段方法遵循 DataObject 的路径规则。写入自动创建缺失的
     * 中间对象，共用前缀的路径写入同一子对象。put 拒绝重复末级键、非法键和 Java null。
     * 所有入口在返回前完成可变输入隔离。需要显式空值时调用 putNull。
     */
    interface Builder {
        /** 复用已有的不可变值，包括没有本地编解码器的值。 */
        Builder put(String key, DataValue value);

        /**
         * 自动推断类型。支持基础值、字节数组、DataObject、List、字符串键 Map
         * 和已注册的 Java 类型。容器内部的 null 转为显式空值。
         * 递归处理容器，拒绝循环、超限和类型歧义。
         */
        Builder put(String key, Object value);

        /**
         * 按 Map 的迭代顺序批量添加顶层字段。键原样保留，包括点与反斜杠。非空值按 put 规则处理，
         * null 值等同于 putNull。写入完成后修改源容器不会改变快照。
         * @throws IllegalArgumentException 键非法、与已有键重复或任一字段转换失败。
         *         整批拒绝，构建器保持调用前的状态。
         */
        Builder putAll(Map<String, ?> fields);

        /**
         * 将输入 Map 的顶层键按点分路径批量添加，值中嵌套 Map 的键仍按原名处理。
         * 允许 position.x 与 position.y 共用父对象。批内同一路径重复、一路径为
         * 另一路径的完整前缀（例如 a 和 a.b）或与已有数据冲突时，与遍历顺序无关，
         * 整批拒绝并保持原状态。空值处理与 putAll 相同。
         * @throws IllegalArgumentException 路径非法、发生冲突或任一字段转换失败
         */
        Builder putPaths(Map<String, ?> fields);

        /** 按指定的类型与版本写入，值与转换器不匹配时抛出 IllegalArgumentException。 */
        Builder put(String key, DataType type, Object value);

        Builder putNull(String key);

        /** 替换已有字段或追加新字段，推断规则与 put 相同。 */
        Builder set(String key, Object value);

        /** 移除末级字段，不存在时无操作，不创建或清除父对象。 */
        Builder remove(String key);

        /** 生成独立快照，后续构建操作不会影响已返回的对象。 */
        DataObject build();
    }
}
