package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//文件虚拟节点，用于进行文件节点的装载。其内部主要多了script以及style的装载
public class FileVNode implements NodeFile, Node {

    private String type;
    private final Map<String, JsonElement> props = new HashMap<>();
    private final List<VNode> children = new ArrayList<>();
    private final Map<String, Map<String, JsonElement>> script = new HashMap<>();
    private final Map<String, Map<String, JsonElement>> style = new HashMap<>();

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
        return null;
    }

    @Override
    public Map<String, Map<String, JsonElement>> getScript() {
        return script;
    }

    @Override
    public Map<String, Map<String, JsonElement>> getStyle() {
        return style;
    }

    @Override
    public Path getFilePath() {
        return null;
    }


}
