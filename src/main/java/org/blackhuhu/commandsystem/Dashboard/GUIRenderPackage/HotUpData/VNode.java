package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
虚拟节点控制，每次文件更新都会重建一次虚拟节点树，
该树用于比对现有组件和文件组件的区别进行最小更新控制
 */
public class VNode implements Node {

    private final String type;

    private final Map<String, JsonElement> props = new HashMap<>();

    private final VNode parent;
    private final List<VNode> children = new ArrayList<>();

    public VNode(
            String key,
            VNode parent,
            RenderInformation.LoadInformation jsonType
    ){
        this.type = key;
        this.parent = parent;
        parent.getChildren().add(this);
        this.props.putAll(jsonType.props());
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
    public List<VNode> getChildren() {
        return children;
    }

    @Override
    public Node getParent() {
        return parent;
    }

}
