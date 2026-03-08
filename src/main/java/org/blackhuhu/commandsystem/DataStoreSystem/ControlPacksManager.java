package org.blackhuhu.commandsystem.DataStoreSystem;

import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.FileProcess.BaseFiles;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil.ControlPackClient;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil.ControlPackServer;
import org.blackhuhu.commandsystem.Util.DataUtil.ModControlPackRegister;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ControlPacksManager {
    private static final Map<String, ControlPackServer> builtin_controlPacks = new HashMap<>();
    private static final Map<String, ControlPackServer> custom_controlPacks = new HashMap<>();
    private static BaseFiles baseFiles;
    public static void init(){
        baseFiles = new BaseFiles();
        FileLoadBuiltin();
        FileLoadCustom();
    }

    public static BaseFiles getBaseFiles() {
        return baseFiles;
    }

    public static void FileLoadBuiltin(){
        Path basePath = LoadDataStorer.getBuiltinPath(null);
        List<ModControlPackRegister> registerPacks = ModControlPackList.getControlPackList();
        for (ModControlPackRegister register: registerPacks){

        }
    }

    public static void FileLoadCustom(){
        Path basePath = LoadDataStorer.getCustomPath(null);
        List<Path> customPacks = FileLoader.DirectoryScanner(basePath);
    }

    public static class Client{
        private static final Map<String, ControlPackClient> builtin_controlPacks = new HashMap<>();
        private static final Map<String, ControlPackClient> custom_controlPacks = new HashMap<>();
        private static BaseFiles.BaseFilesClient baseFiles;
        public static void init(){
            baseFiles = new BaseFiles.BaseFilesClient();
            FileLoadBuiltin();
            FileLoadCustom();
        }
        public static BaseFiles.BaseFilesClient getBaseFiles() {
            return baseFiles;
        }

        public static void FileLoadBuiltin(){
            Path basePath = LoadDataStorer.getBuiltinPath(null);
            List<ModControlPackRegister> registerPacks = ModControlPackList.getControlPackList();
            for (ModControlPackRegister register: registerPacks){

            }
        }

        public static void FileLoadCustom(){
            Path basePath = LoadDataStorer.getCustomPath(null);
            List<Path> customPacks = FileLoader.DirectoryScanner(basePath);
        }
    }

    public static class ModControlPackList{
        private static final List<ModControlPackRegister> controlPackList = new ArrayList<>();

        public static void add(ModControlPackRegister packRegister){
            if (!controlPackList.contains(packRegister)){
                controlPackList.add(packRegister);
            }
        }

        public static List<ModControlPackRegister> getControlPackList(){
            return controlPackList;
        }
    }
}
