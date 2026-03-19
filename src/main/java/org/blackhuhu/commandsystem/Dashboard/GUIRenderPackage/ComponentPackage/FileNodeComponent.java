package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent implements NodeFile {
    private final String load_file_name;
    private final Path Load_file_path;


    private final Map<String,Map<String,JsonElement>> script = new HashMap<>();
    private final Map<String,Map<String,JsonElement>> style = new HashMap<>();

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
        return Load_file_path;
    }


    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.load_file_name = getProps().get("path").getAsString();
        this.Load_file_path = build_informations.root().resolve(load_file_name);
        LoadDataStorer.Client.addWatcher(this.Load_file_path,this::run);
    }
    //重载函数，在文件更新位置之后
    private void run(Long modification_time){
        System.out.println("修改时间" + modification_time);
    }

    @Override
    public void close() {
        super.close();
        LoadDataStorer.Client.unregister(this.Load_file_path,this::run);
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

    public String getLoad_file_name() {
        return load_file_name;
    }
}
