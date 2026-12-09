package org.blackhuhu.commandsystem.api;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.blackhuhu.commandsystem.api.util.version.Version;
import org.blackhuhu.commandsystem.register_list.AutoRegistryHandler;
import org.objectweb.asm.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 由核心手动登记扫描规则，再按 FML 扫描顺序分发注册声明。
 * 处理器只登记声明或工厂。扫描完成后，模块从保留下来的类构造实例并绑定桥接方法。
 */
public final class AutoRegistry {

    private AutoRegistry() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(AutoRegistry.class);
    private static final Type VERSION = Type.getType(Version.class);
    private static final Map<String, RegistryHandler> HANDLERS = new HashMap<>();
    private static boolean registering;
    private static boolean started;
    private static volatile boolean ready;

    /** 全部注册声明均已分发，允许为各逻辑端装配实例。 */
    public static boolean isReady() {
        return ready;
    }

    /** 仅在核心登记规则期间调用。普通处理器忽略版本，同键保留最后一条有效声明。 */
    public static synchronized void registerHandler(Class<? extends Annotation> annotation, RegistryHandler handler) {
        if (!registering) {
            throw new IllegalStateException("仅允许在核心登记阶段添加扫描规则");
        }
        String annotationName = annotation.getName();
        if (HANDLERS.putIfAbsent(annotationName, Objects.requireNonNull(handler)) != null) {
            throw new IllegalStateException("重复注册 AutoRegistry Handler: " + annotationName);
        }
    }

    /** 为四参数方法引用提供明确的目标类型，只有直接声明了有效版本的类才会分发。 */
    public static void registerVersionedHandler(Class<? extends Annotation> annotation, VersionedRegistryHandler handler) {
        registerHandler(annotation, handler);
    }

    /** 模组构造期由主线程调用一次，扫描开始前关闭规则登记。 */
    public static synchronized void init() {
        if (started) {
            throw new IllegalStateException("AutoRegistry 已启动");
        }
        started = true;
        registering = true;
        try {
            AutoRegistryHandler.registerAll();
        } finally {
            registering = false;
        }
        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            String modId = scanData.getIModInfoData()
                    .getFirst()
                    .getMods()
                    .getFirst()
                    .getModId();
            scan(scanData, FMLEnvironment.dist, modId, HANDLERS);
        }
        ready = true;
    }

    private record Match(ModFileScanData.AnnotationData data, RegistryHandler handler) {}

    static void scan(ModFileScanData scanData, Dist dist, String modId, Map<String, RegistryHandler> handlers) {
        // FML 4.0.45 的 ModClassVisitor 逐类写入 LinkedHashSet，类内注解顺序不固定。
        Type owner = null;
        ModFileScanData.AnnotationData version = null;
        List<Match> matches = new ArrayList<>();
        for (var data : scanData.getAnnotations()) {
            if (!data.clazz().equals(owner)) {
                if (!matches.isEmpty()) {
                    dispatch(matches, version, dist, modId);
                    matches.clear();
                }
                owner = data.clazz();
                version = null;
            }
            if (VERSION.equals(data.annotationType()) && data.targetType() == ElementType.TYPE) {
                version = data;
                continue;
            }
            RegistryHandler handler = handlers.get(data.annotationType().getClassName());
            if (handler != null) {
                matches.add(new Match(data, handler));
            }
        }
        dispatch(matches, version, dist, modId);
    }

    private static void dispatch(List<Match> matches, ModFileScanData.AnnotationData version, Dist dist, String modId) {
        for (Match match : matches) {
            var data = match.data();
            var handler = match.handler();
            try {
                if (handler instanceof VersionedRegistryHandler versioned) {
                    if (data.targetType() != ElementType.TYPE) {
                        continue;
                    }
                    if (version == null || !(version.annotationData().get("value") instanceof String value)
                            || value.isBlank()) {
                        LOGGER.warn("跳过缺少有效 @Version 的注册类 {} ({}, @{})",
                                data.clazz().getClassName(), modId, data.annotationType().getClassName());
                        continue;
                    }
                    versioned.register(data, dist, modId, value.strip());
                } else {
                    handler.register(data, dist, modId);
                }
            } catch (Throwable e) {
                throw new RuntimeException("AutoRegistry 注册失败: " + modId + " / " + data.memberName(), e);
            }
        }
    }

    /** 注册处理器接口：命中注解时回调（dist 供端别过滤，modId 供日志）。 */
    @FunctionalInterface
    public interface RegistryHandler {
        void register(ModFileScanData.AnnotationData annotation, Dist dist, String modId) throws Throwable;
    }

    /** 仅处理类声明。处理器检查端和业务契约，再按目标表的键比较版本并登记。 */
    @FunctionalInterface
    public interface VersionedRegistryHandler extends RegistryHandler {
        void register(ModFileScanData.AnnotationData annotation, Dist dist, String modId, String version) throws Throwable;

        /** 禁止绕过类级版本检查直接调用普通入口。 */
        @Override
        default void register(ModFileScanData.AnnotationData annotation, Dist dist, String modId) {
            throw new IllegalStateException("版本化处理器必须接收注册类的 @Version");
        }
    }
}
