package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Path;
import java.util.*;

/*
虚拟节点控制，每次文件更新都会重建一次虚拟节点树，
该树用于比对现有组件和文件组件的区别进行最小更新控制
 */
public class VNode implements Node {

    protected final Path root;
    private final String type;

    private final Map<String, JsonElement> props = new HashMap<>();

    private Node parent;
    private final List<VNode> children = new ArrayList<>();

    private NodeFile associationFile = null;

    public VNode(
            String key,
            Node parent,
            RenderInformation.LoadInformation jsonType
    ){
        this.type = key;
        this.parent = parent;
        if (parent instanceof VNode VParent) VParent.getChildren().add(this);
        this.props.putAll(jsonType.props() != null ? jsonType.props() : Collections.emptyMap());
        this.root = jsonType.root();
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public Map<String, JsonElement> getProps() {
        return props;
    }

    @Override
    public NodeFile getAssociationFile() {
        return associationFile;
    }

    @Override
    public void setAssociationFile(NodeFile associationFile) {
        this.associationFile = associationFile;
    }

    @Override
    public void release() {
        this.parent = null;
        this.children.clear();
    }

    @Override
    public boolean isReleasedNode() {
        return this.parent == null && this.children.isEmpty();
    }

    @Override
    public List<VNode> getChildren() {
        return children;
    }
    @Override
    public void addChildren(Node node) {

    }

    @Override
    public Node getParent() {
        return parent;
    }

}
