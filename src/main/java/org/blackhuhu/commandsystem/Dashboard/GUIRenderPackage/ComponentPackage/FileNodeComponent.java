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
import org.blackhuhu.commandsystem.Util.CheckUtil.NodeTreeChecker;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent implements NodeFile {

    private String fileName;

    private final Map<String,Map<String,JsonElement>> script = new HashMap<>();
    private final Map<String,Map<String,JsonElement>> style = new HashMap<>();

    private final Map<String,Set<Node>> nodesCache = new TreeMap<>();
    private final Consumer<Long> watcher = this::run;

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
        filePathInit(load_file_name);
    }

    private void filePathInit(String load_file_name){
        if (load_file_name == null) return;
        Path newFilePath = this.root.resolve(load_file_name);
        Path oldFilePath = getFilePath();
        if (newFilePath.equals(oldFilePath)) return;
        // 文件不存在则直接返回
        if (!newFilePath.toFile().exists()) return;
        // 取消旧监听并清理子节点（如果需要）
        if (oldFilePath != null && !newFilePath.equals(oldFilePath)) {
            LoadDataStorer.Client.unregister(oldFilePath, watcher);
            getChildren().forEach(BaseComponent::close);
        }
        // 统一的初始化逻辑
        this.fileName = load_file_name;
        if (parentNodeIsNotRepeated()) ComponentManager.fileNodeInit(this, this.root, new Builder.ComponentTree());
        LoadDataStorer.Client.addWatcher(getFilePath(), watcher);
    }

    private boolean parentNodeIsNotRepeated(){
        BaseComponent parent_component = this.parent;
        while (parent_component != null){
            if (parent_component instanceof FileNodeComponent file
                    && file.getFilePath().equals(this.getFilePath())){
                return false;
            }
            parent_component = parent_component.getParent();
        }
        return true;
    }

    //重载函数，在文件更新位置之后
    private void run(Long modification_time){
        FileVNode changeNode = ComponentManager.CreateVNodeTree( this.parent, this.root,this.fileName,modification_time);
        if (changeNode.isAvailable()){
            Diff componentDiff = new Diff(this);
            componentDiff.upData(changeNode);
        }
        System.out.println("================");
        NodeTreeChecker.print(this,k -> k.getAssociationFile() == this);
        System.out.println("----------------");
        NodeTreeChecker.print(this);
        System.out.println("================");
    }

    @Override
    public void close() {
        super.close();
        LoadDataStorer.Client.unregister(getFilePath(),watcher);
        this.nodesCache.clear();
    }

    @Override
    public void init(int x, int y, int w, int h) {

    }

    @Override
    public boolean canBeRender() {
        return super.canBeRender();
    }


    @Override
    public Map<String, String> getValue() {
        return super.getValue();
    }


}
