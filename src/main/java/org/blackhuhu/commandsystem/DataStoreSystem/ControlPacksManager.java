package org.blackhuhu.commandsystem.DataStoreSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil.ClientLoadData;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil.ServerLoadData;

public class ControlPacksManager {
    private static ServerLoadData manager;

    public static void init(MinecraftServer server){
        manager = new ServerLoadData(server, server.getResourceManager());
    }

    public static void close(){
        manager = null;
    }

    public static class Client{
        private static ClientLoadData manager;

        public static void init(Minecraft clientMinecraft){
            manager = new ClientLoadData(clientMinecraft,clientMinecraft.getResourceManager());
        }

        public static Minecraft getMinecraft(){
            return manager.minecraft();
        }

        public static void close(){
            manager = null;
        }

    }

}
