package org.blackhuhu.commandsystem.API.GuiFunction;

import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;

import java.util.Map;

@FunctionalInterface
public interface JsonFieldLoader {
    void load(String type, Map<String, ?> props, FileNodeComponent component);
}