package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Path;
import java.util.*;

//文件虚拟节点，用于进行文件节点的装载。其内部主要多了script以及style的装载
public class FileVNode extends VNode implements NodeFile {


    private final String fileName;
    private final Map<String, Map<String, JsonElement>> script = new HashMap<>();
    private final Map<String, Map<String, JsonElement>> style = new HashMap<>();
    private final Map<String,Set<Node>> nodesCache = new TreeMap<>();
    private boolean Available = true;

    public FileVNode(String key, Node parent, RenderInformation.LoadInformation jsonType) {
        super(key, parent, jsonType);
        this.fileName = Optional.ofNullable(getProps().get("path"))
                .map(JsonElement::getAsString)
                .orElse(null);
        ComponentManager.fileNodeInit(this,this.root,new Builder.VNodeTree());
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
        return this.root.resolve(fileName);
    }

    @Override
    public Path getRoot() {
        return this.root;
    }

    @Override
    public boolean isAvailable() {
        return this.Available;
    }

    @Override
    public void setAvailable(boolean available) {
        this.Available = available;
    }

    @Override
    public Map<String, Set<Node>> getTreeNodeList() {
        return this.nodesCache;
    }


}
