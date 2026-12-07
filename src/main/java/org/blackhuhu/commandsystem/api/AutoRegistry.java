package org.blackhuhu.commandsystem.api;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AutoRegistry —— 注解自动注册骨架（自老项目移植，2026-08-12 备份版）：
 * 构造期经 {@link #init()} 遍历 NeoForge 的全部 mod 扫描数据，把命中的注解按
 * {@link #registerHandler} 登记的规则分发注册——注解到注册逻辑的通用总线，
 * 具体 注册什么 由各 handler 决定（如 {@code register/LuaApiAutoRegistry}）。
 *
 * <p>用法：mod 构造期先 {@code registerHandler(注解类, handler)} 登记规则，
 * 再调 {@link #init()} 一次性扫描执行。仅 mod 环境（FML 已启动）可调；
 * 纯 JVM 测试不走本类（对应注册走显式入口，幂等去重保证双轨并存）。
 */
public final class AutoRegistry {

    private AutoRegistry() {
    }

    /** 注解类名 → 注册处理器。 */
    private static final Map<String, RegistryHandler> HANDLERS = new HashMap<>();

    /** 注册一个自动注册规则（注解 → 处理器；重复注册同一注解抛异常）。 */
    public static void registerHandler(Class<? extends Annotation> annotation, RegistryHandler handler) {
        String annotationName = annotation.getName();
        if (HANDLERS.containsKey(annotationName)) {
            throw new IllegalStateException("重复注册 AutoRegistry Handler: " + annotationName);
        }
        HANDLERS.put(annotationName, handler);
    }

    /** 扫描全部 mod 的注解数据并执行登记的注册规则（构造期调用一次）。 */
    public static void init() {
        var currentDist = FMLEnvironment.dist;
        List<ModFileScanData> scanDataList = ModList.get().getAllScanData();
        for (ModFileScanData scanData : scanDataList) {
            String modId = scanData.getIModInfoData()
                    .getFirst()
                    .getMods()
                    .getFirst()
                    .getModId();
            for (ModFileScanData.AnnotationData annotation : scanData.getAnnotations()) {
                RegistryHandler handler = HANDLERS.get(annotation.annotationType().getClassName());
                if (handler == null) {
                    continue;
                }
                try {
                    handler.register(annotation, currentDist, modId);
                } catch (Throwable e) {
                    throw new RuntimeException("AutoRegistry 注册失败: " + annotation.memberName(), e);
                }
            }
        }
    }

    /** 注册处理器接口：命中注解时回调（dist 供端别过滤，modId 供日志）。 */
    @FunctionalInterface
    public interface RegistryHandler {
        void register(ModFileScanData.AnnotationData annotation,
                      net.neoforged.api.distmarker.Dist dist,
                      String modId) throws Throwable;
    }
}
