package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.Util.FileProcess.JsonLoad;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ComponentManager {

    //json解析注册，
    public static class JSONParsing {
        // key -> 解析函数
        private static final Map<String, Function<JsonObject, Object>> registry = new HashMap<>();

        public static void register(String key, Function<JsonObject, Object> parser) {
            registry.put(key, parser);
        }
        /**
         * 从 JSON 数据中读取值，如果失败返回默认值
         * @param key 注册时使用的 key
         * @param object JSON 数据
         * @param defaultValue 默认值
         * @param <T> 返回值类型
         * @return 解析后的值或默认值
         */
        @SuppressWarnings("unchecked")
        public static <T> T get(String key, JsonObject object, T defaultValue) {
            if (!registry.containsKey(key) || object == null) {
                return defaultValue;
            }
            try {
                Object value = registry.get(key).apply(object);
                if (value == null) return defaultValue;
                return (T) value;
            } catch (Exception e) {
                return defaultValue;
            }
        }
    }

    public static class componentRegistration {

        @FunctionalInterface
        public interface ComponentBuilder<T extends BaseComponent> {
            T build(
                    BaseComponent parent,
                    JsonLoad.RenderInformationType jsonType
            );
        }

        private static final Map<String, ComponentBuilder<?>> REGISTRY = new HashMap<>();

        private static final Map<String, StackTraceElement> REGISTER_SOURCE = new HashMap<>();


        public static <T extends BaseComponent> void register(
                String modName,
                String componentName,
                ComponentBuilder<T> builder
        ) {

            String key = modName + ":" + componentName;

            StackTraceElement caller =
                    Thread.currentThread().getStackTrace()[2];

            if (REGISTRY.containsKey(key)) {

                StackTraceElement original = REGISTER_SOURCE.get(key);

                throw new IllegalStateException(
                        "重复组件注册: " + key +
                                "\n首次注册位置: "
                                + original.getClassName()
                                + ":" + original.getLineNumber() +
                                "\n重复注册位置: "
                                + caller.getClassName()
                                + ":" + caller.getLineNumber()
                );
            }

            REGISTRY.put(key, builder);
            REGISTER_SOURCE.put(key, caller);
        }


        public static ComponentBuilder<?> getComponent(String key) {

            if (key == null || key.isEmpty())
                throw new IllegalArgumentException("组件key不能为空");

            ComponentBuilder<?> builder = REGISTRY.get(key);

            if (builder == null && !key.contains(":")) {

                String fullKey = CommandSystem.MODID + ":" + key;
                builder = REGISTRY.get(fullKey);

            }

            if (builder == null) {

                throw new IllegalStateException(
                        "组件未注册: " + key +
                                "\n已注册组件: " + REGISTRY.keySet()
                );
            }

            return builder;
        }


        public static BaseComponent create(
                String key,
                BaseComponent parent,
                JsonLoad.RenderInformationType jsonType
        ) {

            return getComponent(key).build(parent, jsonType);

        }

    }
}
