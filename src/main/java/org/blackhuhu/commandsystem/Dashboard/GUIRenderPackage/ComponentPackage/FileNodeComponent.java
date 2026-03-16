package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent {
    private final String load_file_name;
    private final Path Load_file_path;

    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.load_file_name = getProps().get("path").getAsString();
        this.Load_file_path = build_informations.root().resolve(load_file_name);
        LoadDataStorer.Client.addWatcher(this.Load_file_path,this::run);
    }
    //重载函数，在文件更新位置之后
    private void run(Long modification_time){
        System.out.println("修改时间" + modification_time);
        GUIFileIterator iterator = new GUIFileIterator(this);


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
    public <T extends BaseComponent> T getParent() {
        return null;
    }

    @Override
    public Map<String, String> getValue() {
        return Map.of();
    }

    public String getLoad_file_name() {
        return load_file_name;
    }

    public Path getLoad_file_path() {
        return Load_file_path;
    }


}
