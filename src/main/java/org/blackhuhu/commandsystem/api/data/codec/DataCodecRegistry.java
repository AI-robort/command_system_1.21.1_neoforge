package org.blackhuhu.commandsystem.api.data.codec;

import org.blackhuhu.commandsystem.api.DataObject;
import org.blackhuhu.commandsystem.api.data.DataType;
import org.blackhuhu.commandsystem.api.data.DataValue;

import java.util.Optional;

/**
 * 每个逻辑端独立装配的编解码注册表。L 表示这一端采用的 Lua 值类型。
 * Java 和 Lua 各自按完整 DataType 查找，禁止隐式降级或借用另一侧的转换器。
 * 自动推断只用于本地 Java 写入，读取和跨端传输始终使用值携带的确切类型版本。
 * 发布后允许并发查找。已注册的转换器收到非法内容时抛出 IllegalArgumentException，
 * 不得把解码失败当成未注册。
 */
public interface DataCodecRegistry<L> {
    /** 仅登记 Java 转换。同侧重复的类型与版本组合抛出 IllegalArgumentException。 */
    void registerJava(DataType type, JavaDataCodec<?> codec);

    /** 选择已登记的类型作为其 Java 类的默认表示。相同类的不同默认项发生冲突时拒绝发布。 */
    void setJavaDefault(DataType type);

    /** 仅登记 Lua 转换。同侧重复的类型与版本组合抛出 IllegalArgumentException。 */
    void registerLua(DataType type, LuaDataCodec<L> codec);

    /** 完成注册并发布只读索引。发布前转换或发布后变更均抛出 IllegalStateException。 */
    void freeze();

    boolean hasJava(DataType type);

    boolean hasLua(DataType type);

    /**
     * 推断默认类型。按实际类精确查找，单一候选直接使用，多个候选需要明确的默认项。
     * 没有精确候选时，基础整数与浮点数分别规范化为 Long 和 Double，
     * DataObject、List 和字符串键 Map 按内置容器处理。禁止按注册顺序猜测。
     * 无候选或存在歧义时返回 empty，调用方可改用显式类型。
     */
    Optional<DataType> inferJavaType(Object value);

    /**
     * 自动写入。已有 DataValue 直接复用，容器递归处理。缺少唯一类型或非法输入时
     * 抛出 IllegalArgumentException，错误应指出具体字段路径或元素位置。
     */
    DataValue fromJava(Object value);

    /** 显式指定类型并取得独立快照。无匹配 Java 转换器或输入类型不符时抛出 IllegalArgumentException。 */
    DataValue fromJava(DataType type, Object value);

    /** 优先读取匹配的 Java 快照。无匹配 Java 转换器或目标类型不符时抛出 IllegalArgumentException。 */
    <J> J toJava(DataValue value, Class<J> expectedType);

    /** 缺少该版本的 Lua 转换器时返回 empty，组装对象时跳过此字段。 */
    Optional<DataValue> fromLua(DataType type, L value);

    /** 仅在缺少该版本的 Lua 转换器时返回 empty。显式 nil 属于正常的解码结果。 */
    Optional<L> toLua(DataValue value);

    /**
     * 将对象投影成当前帧独享的 Lua 表。逐字段按类型和版本转换，
     * 缺少 Lua 转换器的字段直接省略，其他字段正常保留，源对象不变。
     * 已注册的转换器报错时整次转换失败，不交付部分构造的表。
     */
    L toLuaTable(DataObject object);

    /**
     * 创建只供当前帧使用的延迟视图。字段索引按需转换，pairs 按字段顺序迭代可见值。
     * 省略缺少 Lua 转换器的字段，显式空值映射为 nil。访问坏字段时报错。
     * 已转换的 Lua 值只在本视图内缓存，绝不写入共享 DataValue。
     * 视图不支持写回。需要可写表、rawget 或 next 的脚本使用 toLuaTable。
     */
    L toLuaView(DataObject object);
}
