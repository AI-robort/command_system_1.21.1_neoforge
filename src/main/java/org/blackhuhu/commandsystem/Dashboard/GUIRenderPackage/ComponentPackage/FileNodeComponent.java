package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.util.Map;
@RegisterComponent(name = "file_node")
public class FileNodeComponent extends BaseComponent {
    private final String load_file_name;

    public FileNodeComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        this.load_file_name =(String) build_informations.props().get("path");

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
}
