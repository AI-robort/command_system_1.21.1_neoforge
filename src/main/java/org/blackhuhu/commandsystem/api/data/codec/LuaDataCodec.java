package org.blackhuhu.commandsystem.api.data.codec;

/**
 * 一种类型和版本的 Lua 编解码器。L 为引擎的值类型，Cobalt 接入时使用 LuaValue。
 * 可单独注册。若同一类型版本也注册了 Java 编解码器，双方必须能互读相同的字节格式。
 *
 * <p>由宿主在有权访问该值的 Lua 执行帧内调用。实例可被不同帧并发使用，
 * 不缓存帧或可变 Lua 值。拒绝不支持的值、循环引用、超限、截断及尾随字节，
 * 以 IllegalArgumentException 报错。解码只还原数据，不编译或执行收到的脚本。
 */
public interface LuaDataCodec<L> {
    byte[] encodeLua(L value);

    /** 返回引擎中的值，Lua nil 使用引擎的 nil 值表示，禁止返回 Java null。 */
    L decodeLua(byte[] bytes);
}
