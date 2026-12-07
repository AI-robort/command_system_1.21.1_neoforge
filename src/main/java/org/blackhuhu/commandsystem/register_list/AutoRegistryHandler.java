package org.blackhuhu.commandsystem.register_list;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.blackhuhu.commandsystem.api.AutoRegistry;

/** 集中登记注解与处理器的对应关系，扫描由构造事件统一触发。 */
public final class AutoRegistryHandler {
    private AutoRegistryHandler() {
    }

    /** 每条规则调用一次 {@link AutoRegistry#registerHandler}，同一注解只能登记一次。 */
    public static void registerAll() {
        // 双端通用规则（包括单人游戏的内置服务端）
        // AutoRegistry.registerHandler(注解类.class, 处理器类::onScan);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            // 仅客户端规则
        }

        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            // 仅独立服务端规则
        }
    }
}
