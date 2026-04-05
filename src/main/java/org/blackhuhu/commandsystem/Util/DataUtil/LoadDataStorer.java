package org.blackhuhu.commandsystem.Util.DataUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FilePath;
import org.blackhuhu.commandsystem.Util.CheckUtil.ErrorReporter;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.FileWatcherService;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

public class LoadDataStorer {

    public static Path getBuiltinPath(String detail_path){
        return FileLoader.getOrCreateBasePath(FilePath.Builtin, detail_path);
    }

    public static Path getBuiltinFile(String path){
        return FileLoader.getOrCreateBaseFile(FilePath.Builtin, path, false);
    }


    public static Path getCachePath(String detail_path){
        return FileLoader.getOrCreateBasePath(FilePath.Cache, detail_path);
    }

    public static Path getCacheFile(String path){
        return FileLoader.getOrCreateBaseFile(FilePath.Cache, path, false);
    }


    public static Path getCustomPath(String detail_path){
        return FileLoader.getOrCreateBasePath(FilePath.Custom, detail_path);
    }

    public static Path getCustomFile(String path){
        return FileLoader.getOrCreateBaseFile(FilePath.Custom, path, false);
    }


    public static Path getKeyWordsPath(String detail_path){
        return FileLoader.getOrCreateBasePath(FilePath.KeyWords, detail_path);
    }

    public static Path getKeyWordsFile(String path){
        return FileLoader.getOrCreateBaseFile(FilePath.KeyWords, path, false);
    }


    public static Path getCustomGuiSettingPath(String detail_path){
        return FileLoader.getOrCreateBasePath(FilePath.CustomGuiSetting, detail_path);
    }

    public static Path getCustomGuiSettingFile(String path){
        return FileLoader.getOrCreateBaseFile(FilePath.CustomGuiSetting, path, false);
    }


    public static Path getConfigPath(){
        return FileLoader.getOrCreateBasePath(null, null);
    }

    public static Path getConfigFile(String path){
        return FileLoader.getOrCreateBaseFile(null, path, false);
    }


    public static Path getControlPackPath(String detail_path){
        return FileLoader.getOrCreateBasePath(null, detail_path);
    }

    public static Path getControlPackFile(String path){
        return FileLoader.getOrCreateBaseFile(null, path, false);
    }

    private static ServerLoadData manager;

    public static void init(MinecraftServer server){
        manager = new ServerLoadData(server,server.getResourceManager());
    }

    public static void close(){
        manager = null;
    }

    public static MinecraftServer getMinecraft(){
        if (manager == null) return null;
        else return manager.server();
    }

    public static ResourceManager getResourceManager(){
        if (manager == null) return null;
        else return manager.serverRM();
    }

    public static class Client{

        private static ClientLoadData manager;

        private static FileWatcherService watcherService;

        public static void init(Minecraft client){
            manager = new ClientLoadData(client,client.getResourceManager());
            try {
                watcherService = FileWatcherService.startWatch();
            }catch (IOException e) {
                watcherService = null;
                ErrorReporter.log("ÎÄ¼þ¼àÌý´íÎó",e,true);
            }
        }
        public static void addWatcher(Path file, Consumer<Long> callback) {
            if (watcherService == null) return;
            try {
                watcherService.register(file, callback);
            } catch (IOException e) {
                ErrorReporter.log("ÎÄ¼þ¼àÌý×¢²áÊ§°Ü: " + file, e, true);
            }
        }
        public static void unregister(Path file, Consumer<Long> callback) {
            if (watcherService == null || file == null) return;
            watcherService.unregister(file, callback);
        }
        public static void unregister(Path file) {

            if (watcherService == null) return;

            watcherService.unregister(file, null);
        }


        public static void close(){
            manager = null;
        }

        public static Minecraft getMinecraft(){
            if (manager == null) return null;
            else return manager.minecraft();
        }

        public static @NotNull ResourceManager getResourceManager(){
            if (manager == null) manager = new ClientLoadData(Minecraft.getInstance(),Minecraft.getInstance().getResourceManager());
            return manager.ClientRM();
        }

        public record ClientLoadData(Minecraft minecraft, ResourceManager ClientRM) {
        }
    }

    public record ServerLoadData(MinecraftServer server, ResourceManager serverRM){}
}
