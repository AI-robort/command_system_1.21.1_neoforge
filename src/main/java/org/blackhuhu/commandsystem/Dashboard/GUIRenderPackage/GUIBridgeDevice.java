package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

//桥接器，该类的作用是注册进GUI系统中，并连接baseComponent组件系统，作为其引擎调用各个方法
public class GUIBridgeDevice extends AbstractWidget {
    public GUIBridgeDevice(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int i, int i1, float v) {

    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {

    }
}
