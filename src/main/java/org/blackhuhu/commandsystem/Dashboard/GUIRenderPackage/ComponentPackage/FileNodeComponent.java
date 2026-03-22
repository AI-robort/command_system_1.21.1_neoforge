package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.FileVNode;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.CheckUtil.NodeTreeChecker;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent implements NodeFile {
    private final Path root;
    private final String fileName;

    private final Map<String,Map<String,JsonElement>> script = new HashMap<>();
    private final Map<String,Map<String,JsonElement>> style = new HashMap<>();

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
        return this.root.resolve(this.fileName);
    }

    @Override
    public boolean isAvailable() {
        return this.Available;
    }

    @Override
    public void setAvailable(boolean available) {
        this.Available = available;
    }

    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.fileName = getProps().get("path").getAsString();
        this.root = build_informations.root();
        LoadDataStorer.Client.addWatcher(this.root.resolve(this.fileName),this::run);
    }
    //重载函数，在文件更新位置之后
    private void run(Long modification_time){
        FileVNode changeNode = ComponentManager.CreateVNodeTree( this.parent_component, this.root,this.fileName,modification_time);
        if (changeNode.isAvailable()) NodeTreeChecker.print(changeNode);
        else System.out.println("文件不合法");
    }

    @Override
    public void close() {
        super.close();
        LoadDataStorer.Client.unregister(this.root.resolve(this.fileName),this::run);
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
