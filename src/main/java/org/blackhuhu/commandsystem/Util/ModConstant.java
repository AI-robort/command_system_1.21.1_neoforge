package org.blackhuhu.commandsystem.Util;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.blackhuhu.commandsystem.CommandSystem;

public class ModConstant {
    public static MinecraftServer getServer() {
        return CommandSystem.SERVER;
    }

    @OnlyIn(value = Dist.CLIENT)
    public static class clientConstant{
        public static Minecraft getClient() {
            return Minecraft.getInstance();
        }
    }
}
