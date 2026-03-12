package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage;

import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.util.Map;

@RegisterComponent(name = "empty")
public class EmptyComponent extends BaseComponent {

    public EmptyComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations) {
        super(parent_component, build_informations);
        System.out.println("空组件正常生成");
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
}
