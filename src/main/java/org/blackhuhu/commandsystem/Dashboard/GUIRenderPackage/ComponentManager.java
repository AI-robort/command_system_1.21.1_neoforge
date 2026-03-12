package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.JsonLoadUnit;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

public class ComponentManager {

    public static BaseComponent CreateComponentTree( Path root, String fileName){
        Map<String,Object> props = new HashMap<>();
        Deque<GUIFileIterator> stack = new ArrayDeque<>();
        props.put("path",fileName);
        BaseComponent component = componentRegistration.create("file_node",null,new RenderInformation.LoadInformation(props));
        if (component instanceof FileNodeComponent fileNodeComponent){
            GUIFileIterator iterator = new GUIFileIterator(root,fileNodeComponent);
            stack.push(iterator);
        }
        while (!stack.isEmpty()){
            GUIFileIterator top = stack.peek();
            JsonLoadUnit unit = top.next();
            if (unit != null) {
                System.out.println(top.getUsingType()+" " + top.parentFinishedCount() + " " +  unit.type());
            }
            else stack.pop();
        }
        return null;
    }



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

        private static final Map<String, BaseComponent.ComponentBuilder<?>> REGISTRY = new HashMap<>();

        private static final Map<String, StackTraceElement> REGISTER_SOURCE = new HashMap<>();


        public static <T extends BaseComponent> void register(
                String modName,
                String componentName,
                BaseComponent.ComponentBuilder<T> builder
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


        public static BaseComponent.ComponentBuilder<?> getComponent(String key) {

            if (key == null || key.isEmpty())
                throw new IllegalArgumentException("组件key不能为空");

            BaseComponent.ComponentBuilder<?> builder = REGISTRY.get(key);

            if (builder == null && !key.contains(":")) {

                String fullKey = CommandSystem.MODID + ":" + key;
                builder = REGISTRY.get(fullKey);

            }

            return builder;
        }


        public static BaseComponent create(
                String key,
                BaseComponent parent,
                RenderInformation.LoadInformation jsonType
        ) {
            return Optional.ofNullable(getComponent(key))
                    .map(key1 -> key1.build(parent, jsonType))
                    .orElse(null);
        }

        public static void printSize(){
            System.out.println(REGISTRY.size());
        }
    }
}
