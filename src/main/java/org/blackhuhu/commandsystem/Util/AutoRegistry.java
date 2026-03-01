package org.blackhuhu.commandsystem.Util;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AutoRegistry {

    private AutoRegistry() {}

    /*
     注解类名 -> 注册处理器
     */
    private static final Map<String, RegistryHandler> HANDLERS =
            new HashMap<>();


    /*
     注册一个自动注册规则
     */
    public static void registerHandler(
            Class<? extends Annotation> annotation,
            RegistryHandler handler

    ) {
        String annotationName = annotation.getName();
        if (HANDLERS.containsKey(annotationName)) {
            throw new IllegalStateException(
                    "重复注册 AutoRegistry Handler: "
                            + annotationName
            );
        }
        HANDLERS.put(annotationName, handler);
    }


    /*
     扫描并执行自动注册
     */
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
                if (handler == null) continue;
                try {handler.register( annotation, currentDist,modId);}
                catch (Exception e) {
                    throw new RuntimeException("AutoRegistry 注册失败: " + annotation.memberName(), e);
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }


    /*
     注册处理器接口
     */
    @FunctionalInterface
    public interface RegistryHandler {
        void register(
                ModFileScanData.AnnotationData annotation,
                net.neoforged.api.distmarker.Dist dist,
                String modID
        ) throws Throwable;
    }

}
