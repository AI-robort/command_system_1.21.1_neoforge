package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import org.blackhuhu.commandsystem.API.GuiFunction.FileNodeCreator;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.FileNodeInit;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.function.Function;

/*
创造文件虚拟节点的建造方法，该方法用于创建虚拟树、
比对文件树之间的不同以及更新的控制
 */
public class Builder {

    public static class ComponentCreate implements FileNodeCreator<FileNodeComponent>{
        @Override
        public FileNodeComponent createRoot(Node parent, Path root, String fileName) {
            Map<String,JsonElement> props = new HashMap<>();
            props.put("path",new JsonPrimitive(fileName));
            BaseComponent component = ComponentManager.componentRegistration.create("file_node",
                    (BaseComponent) parent,
                    new RenderInformation.LoadInformation(root, props));
            return (FileNodeComponent) component;
        }
    }

    public static class ComponentTree implements FileNodeInit<FileNodeComponent> {
        @Override
        public Node createNode(String type, Node parent, RenderInformation.LoadInformation info) {
            return  ComponentManager.componentRegistration.create(type,
                    (BaseComponent) parent,
                    info);
        }

        public Node createReleasedNode(String type, Path root) {
            Map<String,JsonElement> props = new HashMap<>();
            BaseComponent component = ComponentManager.componentRegistration.create(type,
                    (BaseComponent) null,
                    new RenderInformation.LoadInformation(root, props));
            component.release(k -> true);
            return  component;
        }

        @Override
        public void onScript(String type, Map<String, JsonElement> props, FileNodeComponent node) {
            ComponentManager.JSONScript.parse(type, props, node);
        }

        @Override
        public void onStyle(String type, Map<String, JsonElement> props, FileNodeComponent node) {
            ComponentManager.JSONStyle.parse(type, props, node);
        }

        @Override
        public void onAssociation(Node node, FileNodeComponent fileNode) {
            node.setAssociationFile(fileNode);
            fileNode.getTreeNodeList().computeIfAbsent(node.getType(), k -> new LinkedHashSet<>()).add(node);
        }
    }

    public static class VNodeCreate implements FileNodeCreator<FileVNode>{
        @Override
        public FileVNode createRoot(Node parent,Path root, String fileName) {
            Map<String,JsonElement> props = new HashMap<>();
            props.put("path",new JsonPrimitive(fileName));
            return new FileVNode("file_node", parent,new RenderInformation.LoadInformation(root,props));
        }
    }

    public static class VNodeTree implements FileNodeInit<FileVNode> {

        @Override
        public Node createNode(String type, Node parent, RenderInformation.LoadInformation info) {
            return new VNode(type, parent,info);
        }

        @Override
        public void onScript(String type, Map<String, JsonElement> props, FileVNode node) {
            ComponentManager.JSONScript.parse(type, props, node);
        }

        @Override
        public void onStyle(String type, Map<String, JsonElement> props, FileVNode node) {
            ComponentManager.JSONStyle.parse(type, props, node);
        }

        @Override
        public void onAssociation(Node node, FileVNode fileNode) {
            node.setAssociationFile(fileNode);
            fileNode.getTreeNodeList().computeIfAbsent(node.getType(), k -> new LinkedHashSet<>()).add(node);
        }
    }
}
