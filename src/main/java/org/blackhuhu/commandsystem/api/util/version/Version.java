package org.blackhuhu.commandsystem.api.util.version;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 注册类自身的实现版本，按 FML 的 Maven 版本规则比较。
 * 仅版本化处理器要求此注解。子类需独立声明，指令等桥接方法随所属实例生效。
 * 与编解码器的数据格式版本、API 引入版本相互独立。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Version {
    String value();
}
