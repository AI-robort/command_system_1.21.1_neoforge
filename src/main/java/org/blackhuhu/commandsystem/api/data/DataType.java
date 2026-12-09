package org.blackhuhu.commandsystem.api.data;

/**
 * 跨端稳定的类型标识。id 使用 namespace:path，version 为正整数。
 * 二进制布局不兼容时增加版本。不同版本可并存，匹配时必须同时核对两项。
 * 注册和收包时校验标识，禁止使用 Java 类名或本机注册次序作为协议编号。
 */
public record DataType(String id, int version) {}
