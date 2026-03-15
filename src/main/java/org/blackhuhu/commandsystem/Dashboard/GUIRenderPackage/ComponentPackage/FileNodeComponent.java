package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.GUIFileIterator;

import java.nio.file.Path;
import java.util.Map;
@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent {
    private final String load_file_name;

    private final Path Load_file_path;

    private final Runnable runnable;

    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.load_file_name =(String) build_informations.props().get("path");
        this.Load_file_path = build_informations.root().resolve(load_file_name);
        runnable = this::run;
        LoadDataStorer.Client.addWatcher(this.Load_file_path,runnable);
    }

    private void run(){
        System.out.println("¸üÐÂ"+ this.Load_file_path);
    }

    @Override
    public void close() {
        super.close();
        LoadDataStorer.Client.unregister(this.Load_file_path,this.runnable);
    }

    public Runnable getRunnable(){
        return runnable;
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
