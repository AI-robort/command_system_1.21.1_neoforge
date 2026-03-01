package org.blackhuhu.commandsystem.API.AutoRegister;


import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegisterComponent {
    /**
     * 组件名称
     */
    String name();

    /**
     * 运行端
     * 默认 BOTH
     */
    RunSide side() default RunSide.BOTH;

}