package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.blackhuhu.commandsystem.API.GuiFunction.ComponentBridge;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Util.CheckUtil.NodeTreeChecker;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

//桥接器，该类的作用是注册进GUI系统中，并连接baseComponent组件系统，作为其引擎调用各个方法
public class GUIBridgeDevice extends AbstractWidget implements ComponentBridge {
    private final Path loadGUIPath;
    private final FileNodeComponent usingComponent;

    public GUIBridgeDevice(Path root,String fileName) {
        super(0, 0, 1, 1, Component.nullToEmpty(""));
        this.loadGUIPath = root.resolve(fileName);
        this.usingComponent = ComponentManager.CreateComponentTree(null, root,fileName);
//        System.out.println("===============");
//        NodeTreeChecker.print(usingComponent);
//        System.out.println("---------------");
//        NodeTreeChecker.print(usingComponent,k -> k.getAssociationFile() == usingComponent);
//        System.out.println("===============");
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int i, int i1, float v) {

    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {

    }

    @Override
    public void init(int x, int y, int w, int h) {
        this.setX(x);this.setY(y);
        this.width = w;this.height = h;
        this.usingComponent.init(this.getX(),this.getY(),this.getWidth(),this.getHeight());
    }

    @Override
    public void close() {
        usingComponent.close();
    }

    public Path getLoadGUIPath() {
        return loadGUIPath;
    }

    public BaseComponent getUsingComponent() {
        return usingComponent;
    }
}
