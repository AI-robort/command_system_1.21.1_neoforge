package org.blackhuhu.commandsystem.API.GuiFunction;

import net.minecraft.client.gui.GuiGraphics;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface CustomFunction {
    void run(String functionKey, FileNodeComponent node);
}
