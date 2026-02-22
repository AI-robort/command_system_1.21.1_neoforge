package org.blackhuhu.commandsystem.Dashboard.KeyBind;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.neoforged.jarjar.nio.util.Lazy;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

public class Keybind {
    public static final String CommandKey = "key.command_system.command_key";
    public static final String CommandPackKey = "key.command_system.command_pack";
    public static final String KeyBroad = "key.category.commandSystem";
    public static final Lazy<KeyMapping> CommandView = Lazy.of(() ->
            new KeyMapping(
                    CommandKey,
                    KeyConflictContext.UNIVERSAL,
                    KeyModifier.NONE,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_V,
                    KeyBroad
            )
    );

    public static final Lazy<KeyMapping> CommandPack =  Lazy.of(() ->
            new KeyMapping(
                    CommandPackKey,
                    KeyConflictContext.UNIVERSAL,
                    KeyModifier.ALT,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_V,
                    KeyBroad
            )
    );




}
