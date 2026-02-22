package org.blackhuhu.commandsystem.Dashboard.KeyBind;


import org.blackhuhu.commandsystem.Dashboard.CustomControlPackageGUI.PackGUIManager;

public class KeyAction {


    public static void tick() {
        if (Keybind.CommandView.get().consumeClick()) {
            System.out.println("按下");
        }

        if (Keybind.CommandPack.get().consumeClick()) {
            PackGUIManager.GUIswitch();
        }

    }
}
