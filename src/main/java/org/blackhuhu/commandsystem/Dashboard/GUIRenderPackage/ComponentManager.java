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
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.*;
//组件树核心逻辑，用于根据文件内容生成对应的节点树
public class ComponentManager {
    private record VNodeCache(Long time,boolean useAble,FileVNode root){}

    //组件树装载
    public static FileNodeComponent CreateComponentTree(Node parent, @NotNull Path root, String fileName) {
        return (new Builder.ComponentCreate()).createRoot(parent,root,fileName);
    }

    //虚拟树加载
    private static VNodeCache cache = null;
    public static FileVNode CreateVNodeTree(Node parent, @NotNull Path root, String fileName, Long time) {
        // 命中缓存直接返回
        if (cache != null && Objects.equals(cache.time(), time) && cache.useAble()) return cache.root();
        // 构建新树
        FileVNode rootNode = (new Builder.VNodeCreate()).createRoot(parent,root,fileName);
        // 不可用直接返回
        if (!canUse(rootNode)) rootNode.setAvailable(false);
        // 更新缓存并返回
        cache = new VNodeCache(time, true, rootNode);
        return rootNode;
    }
    private static boolean canUse(VNode root){
        boolean childBool = true;
        boolean thisBool;
        if (!root.getChildren().isEmpty()){
            for (VNode node : root.getChildren()){
                childBool = canUse(node);
                if (!childBool) break;
            }
        }
        thisBool = componentRegistration.containsKey(root.getType());
        return childBool && thisBool;
    }


    public static <T extends NodeFile & Node> void fileNodeInit(
            T rootNode,
            @NotNull Path root,
            FileNodeInit<T> builder
    ) {
        Deque<Node> node_stack = new ArrayDeque<>();
        node_stack.push(rootNode);
        GUIFileIterator<T> top = new GUIFileIterator<>(rootNode);
        while (true) {
            JsonLoadUnit unit = top.next();
            GUIFileIterator.loadType type = top.getUsingType();
            if (unit != null) {
                if (type == GUIFileIterator.loadType.structure) {
                    Node node = builder.createNode(
                            unit.type(),
                            node_stack.peek(),
                            new RenderInformation.LoadInformation(root, unit.props())
                    );
                    if (node == null) continue;
                    node_stack.push(node);
                    top.pushToNextLevel();
                    builder.onAssociation(node, top.getStorer());
                } else if (type == GUIFileIterator.loadType.script) {
                    builder.onScript(unit.type(), unit.props(), top.getStorer());
                } else if (type == GUIFileIterator.loadType.style) {
                    builder.onStyle(unit.type(), unit.props(), top.getStorer());
                }
            } else if (top.justFinishedLevel()){
                if (type == GUIFileIterator.loadType.structure && !node_stack.isEmpty()) {
                    node_stack.pop();
                }
                top.popToPreLevel();
            } else break;
        }
//        return rootNode;
    }

//    //通用树装载逻辑
//    public static <T extends NodeFile & Node> T createTree(
//            Node parent,
//            Path root,
//            String fileName,
//            TreeBuilder<T> builder,
//            Class<T> fileNodeClass
//    ) {
//        Deque<GUIFileIterator<T>> iterator_stack = new ArrayDeque<>();
//        Deque<Node> node_stack = new ArrayDeque<>();
//        T rootNode = builder.createRoot(parent, root, fileName);
//        node_stack.push(rootNode);
//        iterator_stack.push(new GUIFileIterator<>(rootNode));
//        while (!iterator_stack.isEmpty()) {
//            GUIFileIterator<T> top = iterator_stack.peek();
//            JsonLoadUnit unit = top.next();
//            GUIFileIterator.loadType type = top.getUsingType();
//            if (unit != null) {
//                if (type == GUIFileIterator.loadType.structure) {
//                    Node node = builder.createNode(
//                            unit.type(),
//                            node_stack.peek(),
//                            new RenderInformation.LoadInformation(root, unit.props())
//                    );
//                    if (node == null) continue;
//                    node_stack.push(node);
//                    top.pushToNextLevel();
//                    if (fileNodeClass.isInstance(node)) iterator_stack.push(new GUIFileIterator<>(fileNodeClass.cast(node)));
//                    else builder.onAssociation(node, top.getStorer());
//                } else if (type == GUIFileIterator.loadType.script) {
//                    builder.onScript(unit.type(), unit.props(), top.getStorer());
//                } else if (type == GUIFileIterator.loadType.style) {
//                    builder.onStyle(unit.type(), unit.props(), top.getStorer());
//                }
//            } else if (top.justFinishedLevel()){
//                if (type == GUIFileIterator.loadType.structure && !node_stack.isEmpty()) {
//                    node_stack.pop();
//                }
//                top.popToPreLevel();
//            } else {
//                iterator_stack.pop();
//            }
//        }
//        return rootNode;
//    }

    //文件节点的script的处理方法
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
            if (loader != null && component instanceof FileNodeComponent) loader.load(type, props,new RunnableKey(component.getScript()) );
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
            if (loader != null && component instanceof FileNodeComponent) loader.load(type, props, new RunnableKey(component.getStyle()));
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
            if (!key.contains(":")){
                String fullKey = CommandSystem.MODID + ":" + key;
                return REGISTRY.containsKey(fullKey);
            }
            else return REGISTRY.containsKey(key);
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
