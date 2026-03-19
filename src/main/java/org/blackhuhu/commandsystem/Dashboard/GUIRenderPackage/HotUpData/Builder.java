package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.TreeBuilder;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/*
创造文件虚拟节点的建造方法，该方法用于创建虚拟树、
比对文件树之间的不同以及更新的控制
 */
public class Builder {
    public static class ComponentTree implements TreeBuilder<FileNodeComponent> {
        @Override
        public FileNodeComponent createRoot(Path root, String fileName) {
            Map<String,JsonElement> props = new HashMap<>();
            props.put("path",new JsonPrimitive(fileName));
            BaseComponent component = ComponentManager.componentRegistration.create("file_node",
                    (BaseComponent) null,
                    new RenderInformation.LoadInformation(root, props));
            return (FileNodeComponent) component;
        }

        @Override
        public Node createNode(String type, Node parent, RenderInformation.LoadInformation info) {
            return  ComponentManager.componentRegistration.create(type,
                    (BaseComponent) parent,
                    info);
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
            if (node instanceof BaseComponent componentNode) componentNode.setAssociationFile(fileNode);
        }
    }

    public static class VNodeTree implements TreeBuilder<FileVNode> {

        @Override
        public FileVNode createRoot(Path root, String fileName) {
            return null;
        }

        @Override
        public Node createNode(String type, Node parent, RenderInformation.LoadInformation info) {
            return null;
        }

        @Override
        public void onScript(String type, Map<String, JsonElement> props, FileVNode node) {

        }

        @Override
        public void onStyle(String type, Map<String, JsonElement> props, FileVNode node) {

        }

        @Override
        public void onAssociation(Node node, FileVNode fileNode) {

        }
    }
}
