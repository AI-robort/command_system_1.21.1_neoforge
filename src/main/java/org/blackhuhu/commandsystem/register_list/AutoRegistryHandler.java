package org.blackhuhu.commandsystem.register_list;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.blackhuhu.commandsystem.api.AutoRegistry;
import org.blackhuhu.commandsystem.api.data.codec.RegisterDataCodec;
import org.blackhuhu.commandsystem.util.data_object.DataObjectCodecImpl;

/** 集中登记注解与处理器的对应关系，扫描由构造事件统一触发。 */
public final class AutoRegistryHandler {
    private static final DataObjectTypeRegister DATA_TYPES = new DataObjectTypeRegister();

    private AutoRegistryHandler() {
    }

    /** 扫描完成后，每个逻辑端各自构建并持有一份。 */
    public static DataObjectCodecImpl createDataObjects() {
        if (!AutoRegistry.isReady()) throw new IllegalStateException("自动注册尚未完成");
        return DATA_TYPES.create();
    }

    /** 由 {@link AutoRegistry#init()} 手动装配。只登记独立注册项，桥接方法由所属实例绑定。 */
    public static void registerAll() {
        // 双端通用规则（包括单人游戏的内置服务端）
        AutoRegistry.registerVersionedHandler(RegisterDataCodec.class, DATA_TYPES);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            // 仅客户端规则
        }

        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            // 仅独立服务端规则
        }
    }
}
