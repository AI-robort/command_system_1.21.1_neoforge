package org.blackhuhu.commandsystem.Core;


import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.ModFileScanData;

import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.AutoRegister.RunSide;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Util.FileProcess.JsonLoad;


import java.lang.reflect.Constructor;
import java.util.List;

public class ComponentAutoRegistry {

    public static void init() {

        var currentDist = FMLEnvironment.dist;

        List<ModFileScanData> scanDataList =
                ModList.get().getAllScanData();

        String annotationName =
                RegisterComponent.class.getName();

        for (ModFileScanData scanData : scanDataList) {

            for (ModFileScanData.AnnotationData annotation :
                    scanData.getAnnotations()) {

                if (!annotation.annotationType()
                        .getClassName()
                        .equals(annotationName))
                    continue;

                try {

                    register(annotation, currentDist);

                }
                catch (Exception e) {

                    throw new RuntimeException(
                            "组件注册失败: "
                                    + annotation.memberName(),
                            e
                    );

                }

            }

        }

    }


    @SuppressWarnings("unchecked")
    private static void register(
            ModFileScanData.AnnotationData annotation,
            net.neoforged.api.distmarker.Dist currentDist
    ) throws Exception {

        String className = annotation.memberName();

        Class<?> clazz = Class.forName(className);

        if (!BaseComponent.class.isAssignableFrom(clazz))
            return;

        Class<? extends BaseComponent> componentClass =
                (Class<? extends BaseComponent>) clazz;

        RegisterComponent meta =
                componentClass.getAnnotation(
                        RegisterComponent.class
                );

        if (meta == null)
            return;

        // 自动使用默认modid
        String modID = meta.modID().isEmpty()
                ? CommandSystem.MODID
                : meta.modID();

        // 运行端过滤（关键）
        if (!isSideValid(meta.side(), currentDist))
            return;

        Constructor<? extends BaseComponent> constructor =
                componentClass.getConstructor(
                        BaseComponent.class,
                        JsonLoad.RenderInformationType.class
                );

        ComponentManager.componentRegistration.register(

                modID,
                meta.name(),
                componentClass,

                (parent, json) -> {

                    try {

                        return constructor.newInstance(
                                parent,
                                json
                        );

                    }
                    catch (Exception e) {

                        throw new RuntimeException(e);

                    }

                }

        );

    }


    /**
     * 判断side是否合法
     */
    /**
     * 判断side是否合法
     */
    private static boolean isSideValid(
            RunSide side,
            net.neoforged.api.distmarker.Dist current
    ) {

        return switch (side) {

            case BOTH -> true;

            case CLIENT ->
                    current == net.neoforged.api.distmarker.Dist.CLIENT;

            case SERVER ->
                    current == net.neoforged.api.distmarker.Dist.DEDICATED_SERVER;

        };

    }

}
