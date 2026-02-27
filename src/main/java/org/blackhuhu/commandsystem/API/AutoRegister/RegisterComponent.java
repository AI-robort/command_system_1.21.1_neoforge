package org.blackhuhu.commandsystem.API.AutoRegister;


import org.blackhuhu.commandsystem.CommandSystem;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegisterComponent {

    /**
     * modID
     * 默认空字符串 → 自动使用当前modid
     */
    String modID() default CommandSystem.MODID;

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