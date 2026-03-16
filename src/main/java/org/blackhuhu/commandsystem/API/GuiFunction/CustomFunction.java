package org.blackhuhu.commandsystem.API.GuiFunction;

import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.EventData;

@FunctionalInterface
public interface CustomFunction {
    void run(String key, FileNodeComponent node, EventData event);
}