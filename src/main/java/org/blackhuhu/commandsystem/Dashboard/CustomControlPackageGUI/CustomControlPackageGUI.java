package org.blackhuhu.commandsystem.Dashboard.CustomControlPackageGUI;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.GUIBridgeDevice;
import org.blackhuhu.commandsystem.Dashboard.KeyBind.Keybind;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FilePath;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CustomControlPackageGUI extends Screen {
    private final GUIBridgeDevice device = new GUIBridgeDevice(LoadDataStorer.getCustomGuiSettingFile("main.json"));
    public CustomControlPackageGUI() {
        super(Component.nullToEmpty("control pack GUI"));
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(device);
        device.init(0,0,this.width,this.height);
    }

    public <T extends AbstractWidget> void addWidget(List<T> widget){
        for (T t : widget )this.addWidget(t);
    }
    public <T extends AbstractWidget> void addWidget(T widget){
        this.addRenderableWidget(widget);
    }
    public <T extends AbstractWidget> void removedWidget(List<T>  widget){
        for (T t : widget )this.removedWidget(t);
    }

    public <T extends AbstractWidget> void removedWidget(T widget){
        this.removeWidget(widget);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // äÖÈ¾»Ò°µ±³¾°£¨ÍÆ¼ö£©
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        KeyMapping command_pack_key = Keybind.CommandPack.get();

        InputConstants.Key input = InputConstants.getKey(keyCode, scanCode);

        if (command_pack_key.isActiveAndMatches(input)) {
            this.onClose();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

}
