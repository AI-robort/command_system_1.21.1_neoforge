package org.blackhuhu.commandsystem.RegistrationAuto;


import net.neoforged.neoforgespi.language.ModFileScanData;


import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.AutoRegister.RunSide;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;


import java.lang.invoke.*;
import java.lang.reflect.Constructor;

public class ComponentAutoRegistry {

    @SuppressWarnings("unchecked")
    public static void register(

            ModFileScanData.AnnotationData annotation,
            net.neoforged.api.distmarker.Dist currentDist,
            String modID
    ) throws Throwable {
        String className = annotation.clazz().getClassName();
        Class<?> clazz = Class.forName(className, false, Thread.currentThread().getContextClassLoader());
        if (!BaseComponent.class.isAssignableFrom(clazz)) return;
        Class<? extends BaseComponent> componentClass = (Class<? extends BaseComponent>) clazz;
        RegisterComponent meta = componentClass.getAnnotation(RegisterComponent.class);
        if (meta == null) return;

        // 运行端过滤（关键）
        if (!isSideValid(meta.side(), currentDist)) return;

        /*
         * ===== 新实现：读取 BUILDER 字段 =====
         */

        // 获取带指定参数的构造方法
        BaseComponent.ComponentBuilder<? extends BaseComponent> builder = createBuilder(componentClass);

        if (builder == null) System.out.println("错误注册");

        // 执行注册（保留原有逻辑）
        ComponentManager.componentRegistration.register(
                modID,
                meta.name(),
                builder
        );
    }

    @SuppressWarnings("unchecked")
    private static <T extends BaseComponent>
    BaseComponent.ComponentBuilder<T> createBuilder(Class<T> componentClass) throws Throwable {

        Constructor<T> constructor = componentClass.getDeclaredConstructor(
                BaseComponent.class,
                RenderInformation.RenderInformationType.class
        );

        constructor.setAccessible(true);

        MethodHandles.Lookup lookup = MethodHandles.lookup();

        MethodHandle constructorHandle = lookup.unreflectConstructor(constructor);

        CallSite site = LambdaMetafactory.metafactory(

                lookup,

                "build",

                MethodType.methodType(BaseComponent.ComponentBuilder.class),

                MethodType.methodType(
                        BaseComponent.class,
                        BaseComponent.class,
                        RenderInformation.RenderInformationType.class
                ),

                constructorHandle,

                MethodType.methodType(
                        componentClass,
                        BaseComponent.class,
                        RenderInformation.RenderInformationType.class
                )
        );
        return (BaseComponent.ComponentBuilder<T>) site.getTarget().invokeExact();
    }

    /*
      判断side是否合法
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
