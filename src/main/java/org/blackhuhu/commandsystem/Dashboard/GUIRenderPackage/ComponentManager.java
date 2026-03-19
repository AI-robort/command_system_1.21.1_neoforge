package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.*;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.Builder;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.FileVNode;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.VNode;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.JsonLoadUnit;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.*;

public class ComponentManager {

    //树节点装载函数，通过读取外部文件进行组件树的装载
    public static BaseComponent CreateComponentTree(Path root, String fileName) {
        return createTree(root, fileName, new Builder.ComponentTree(), FileNodeComponent.class);
    }

    public static FileVNode CreateVNodeTree(Path root, String fileName) {
        return createTree(root, fileName, new Builder.VNodeTree(),FileVNode.class);
    }

    public static <T extends NodeFile & Node> T createTree(
            Path root,
            String fileName,
            TreeBuilder<T> builder,
            Class<T> fileNodeClass
    ) {
        Deque<GUIFileIterator<T>> stack = new ArrayDeque<>();
        Deque<Node> nodeStack = new ArrayDeque<>();
        T rootNode = builder.createRoot(root, fileName);
        nodeStack.push(rootNode);
        stack.push(new GUIFileIterator<>(rootNode));
        while (!stack.isEmpty()) {
            GUIFileIterator<T> top = stack.peek();
            JsonLoadUnit unit = top.next();
            if (unit != null) {
                int popCount = top.parentFinishedCount();
                for (int i = 0; i < popCount; i++) {
                    if (!nodeStack.isEmpty()) nodeStack.pop();
                }
                GUIFileIterator.loadType type = top.getUsingType();
                if (type == GUIFileIterator.loadType.structure) {
                    Node node = builder.createNode(
                            unit.type(),
                            nodeStack.peek(),
                            new RenderInformation.LoadInformation(root, unit.props())
                    );
                    if (node == null) continue;
                    if (haveChildren(unit)) nodeStack.push(node);
                    if (fileNodeClass.isInstance(node)) {
                        stack.push(new GUIFileIterator<>(fileNodeClass.cast(node)));
                    } else builder.onAssociation(node, top.getStorer());
                } else if (type == GUIFileIterator.loadType.script) {
                    builder.onScript(unit.type(), unit.props(), top.getStorer());
                } else if (type == GUIFileIterator.loadType.style) {
                    builder.onStyle(unit.type(), unit.props(), top.getStorer());
                }
            } else {
                stack.pop();
            }
        }
        return rootNode;
    }

    private static boolean haveChildren(JsonLoadUnit unit){
        return unit.children() != null && !unit.children().isEmpty();
    }


    public static class JSONScript {

        private static final Map<String, JsonFieldLoader> LOADERS = new HashMap<>();
        private static final Map<
                String,
                Map<Class<? extends EventData>, BuiltinFunction<? extends EventData>>
                > FUNCTIONS = new HashMap<>();
        private static CustomFunction uppercaseParser;

        public static void register(String type, JsonFieldLoader loader) {
            LOADERS.put(type, loader);
        }

        public static void parse(String type, Map<String, JsonElement> props, NodeFile component) {
            JsonFieldLoader loader = LOADERS.get(type);
            if (loader != null) loader.load(type, props, component.getScript());
            else ScriptLoader.common(type,props,component.getScript());
        }

        public static <T extends EventData> void registerFunction(
                String key,
                Class<T> eventType,
                BuiltinFunction<T> function
        ) {
            FUNCTIONS
                    .computeIfAbsent(key, k -> new HashMap<>())
                    .put(eventType, function);
        }

        @SuppressWarnings("unchecked")
        public static <T extends EventData> void runFunction(
                String key,
                FileNodeComponent node,
                T event
        ) {

            if (key == null || key.isEmpty()) return;
            char first = key.charAt(0);
            if (Character.isUpperCase(first)) {
                if (uppercaseParser != null) {
                    try {
                        uppercaseParser.run(key, node, event);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                return;
            }

            Map<Class<? extends EventData>, BuiltinFunction<? extends EventData>> map = FUNCTIONS.get(key);
            if (map == null) return;
            BuiltinFunction<? extends EventData> raw = map.get(event.getClass());
            if (raw == null) return;
            BuiltinFunction<T> function = (BuiltinFunction<T>) raw;
            try {
                function.run(node, event);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public static class JSONStyle {

        // type -> loader（你原本的结构）
        private static final Map<String, JsonFieldLoader> LOADERS = new HashMap<>();

        // readerName -> reader
        private static final Map<String, JsonTypeReader<?>> TYPE_READERS = new HashMap<>();

        // key -> readerName
        private static final Map<String, String> KEY_MAPPING = new HashMap<>();


        /* ---------- loader注册 ---------- */

        public static void register(String type, JsonFieldLoader loader) {
            LOADERS.put(type, loader);
        }

        public static void parse(String type, Map<String, JsonElement> props, NodeFile component) {
            JsonFieldLoader loader = LOADERS.get(type);
            if (loader != null) loader.load(type, props, component.getStyle());
            else StyleLoader.common(type,props,component.getStyle());
        }


        /* ---------- reader注册 ---------- */

        public static <T> void registerTypeReader(String name, JsonTypeReader<T> reader) {
            TYPE_READERS.put(name, reader);
        }

        public static void registerKey(String key, String readerName) {
            KEY_MAPPING.put(key, readerName);
        }


        /* ---------- 读取字段 ---------- */

        @SuppressWarnings("unchecked")
        public static <T> T read(Map<String, JsonElement> props, String key, T defaultValue) {

            JsonElement element = props.get(key);

            if (element == null || element.isJsonNull()) {
                return defaultValue;
            }

            String readerName = KEY_MAPPING.get(key);
            if (readerName == null) {
                return defaultValue;
            }

            JsonTypeReader<T> reader =
                    (JsonTypeReader<T>) TYPE_READERS.get(readerName);

            if (reader == null) {
                return defaultValue;
            }

            return reader.read(element, defaultValue);
        }
    }

    public static class componentRegistration {

        private static final Map<String, BaseComponent.NodeFactory<?>> REGISTRY = new HashMap<>();

        private static final Map<String, StackTraceElement> REGISTER_SOURCE = new HashMap<>();


        public static <T extends BaseComponent> void register(
                String modName,
                String componentName,
                BaseComponent.NodeFactory<T> builder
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

        public static boolean containsKey(String key){
            return REGISTRY.containsKey(key);
        }

        public static BaseComponent.NodeFactory<?> getComponent(String key) {
            if (key == null || key.isEmpty())
                throw new IllegalArgumentException("组件key不能为空");
            BaseComponent.NodeFactory<?> builder = REGISTRY.get(key);
            if (builder == null && !key.contains(":")) {
                String fullKey = CommandSystem.MODID + ":" + key;
                builder = REGISTRY.get(fullKey);
            }
            return builder;
        }

        public static VNode create(
                String key,
                VNode parent,
                RenderInformation.LoadInformation jsonType
        ){
            return new VNode(key,parent,jsonType);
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
