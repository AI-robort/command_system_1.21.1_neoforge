package org.blackhuhu.commandsystem.API.GuiFunction;

import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.EventData;

@FunctionalInterface
public interface BuiltinFunction<T extends EventData> {
    void run(FileNodeComponent node, T event);
}
