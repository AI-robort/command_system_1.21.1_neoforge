package org.blackhuhu.commandsystem.api.data.codec;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将编解码器类加入统一扫描。实现 JavaDataCodec 或 LuaDataCodec 即可，
 * 也可同时实现两者。每个逻辑端在装配时根据实例实现的接口分别登记。
 * 同一类型版本允许两个类各提供一侧。同一侧重复登记时报错。
 * 例如 {@code @RegisterDataCodec(id = "example:mesh", version = 1)}。
 * 收到网络数据时只能查找本地已注册的类型，不能依据报文加载类。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegisterDataCodec {
    String id();
    int version();

    /** 同一 Java 类有多个表示时，指定自动写入采用的类型版本。仅 Lua 注册不得声明此项。 */
    boolean defaultForJava() default false;
}
