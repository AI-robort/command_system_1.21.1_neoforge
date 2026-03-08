package org.blackhuhu.commandsystem.Dashboard.KeyBind;


import net.minecraft.client.Minecraft;
import org.blackhuhu.commandsystem.Dashboard.CustomControlPackageGUI.CustomControlPackageGUI;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacksManager;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;

public class KeyAction {


    public static void tick() {
        if (Keybind.CommandView.get().consumeClick()) {
            System.out.println("按下");
        }

        if (Keybind.CommandPack.get().consumeClick()) {
            Minecraft mc = LoadDataStorer.Client.getMinecraft();
            // 没进世界时不允许打开
            if (mc.level == null) return;
            mc.setScreen(new CustomControlPackageGUI());
        }

    }
}
