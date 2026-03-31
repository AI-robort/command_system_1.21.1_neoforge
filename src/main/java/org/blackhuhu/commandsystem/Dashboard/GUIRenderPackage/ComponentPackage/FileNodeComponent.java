package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.Builder;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.Diff;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.FileVNode;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;

import java.nio.file.Path;
import java.util.*;

@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent implements NodeFile {

    private String fileName;

    private final Map<String,Map<String,JsonElement>> script = new HashMap<>();
    private final Map<String,Map<String,JsonElement>> style = new HashMap<>();

    private final Map<String,Set<Node>> nodesCache = new TreeMap<>();

    private boolean Available = true;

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
        return Optional.ofNullable(this.fileName)
                .map(this.root::resolve)
                .orElse(null);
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
    public Map<String, Set< Node>> getTreeNodeList() {
        return this.nodesCache;
    }


    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.propsInit();
    }

    @Override
    public void propsInit() {
        String load_file_name = Optional.ofNullable(getProps().get("path"))
                .map(JsonElement::getAsString)
                .orElse(null);

        if (load_file_name == null) return;

        Path newFilePath = this.root.resolve(load_file_name);
        Path oldFilePath = getFilePath();

        // 文件不存在则直接返回
        if (!newFilePath.toFile().exists()) return;

        // 取消旧监听并清理子节点（如果需要）
        if (oldFilePath != null && !newFilePath.equals(oldFilePath)) {
            LoadDataStorer.Client.unregister(oldFilePath, this::run);
            getChildren().forEach(BaseComponent::close);
        }

        // 统一的初始化逻辑
        this.fileName = load_file_name;
        if (parentNodeIsNotRepeated())ComponentManager.fileNodeInit(this, this.root, new Builder.ComponentTree());
        LoadDataStorer.Client.addWatcher(getFilePath(), this::run);
    }

    private boolean parentNodeIsNotRepeated(){
        return true;
    }


    //重载函数，在文件更新位置之后
    private void run(Long modification_time){
        FileVNode changeNode = ComponentManager.CreateVNodeTree( this.parent_component, this.root,this.fileName,modification_time);
        if (changeNode.isAvailable()) Diff.upData(this,changeNode);
    }

    @Override
    public void close() {
        super.close();
        LoadDataStorer.Client.unregister(getFilePath(),this::run);
        this.nodesCache.clear();
    }

    @Override
    public void init(int x, int y, int w, int h) {

    }

    @Override
    public boolean canBeRender() {
        return false;
    }


    @Override
    public Map<String, String> getValue() {
        return Map.of();
    }


}
