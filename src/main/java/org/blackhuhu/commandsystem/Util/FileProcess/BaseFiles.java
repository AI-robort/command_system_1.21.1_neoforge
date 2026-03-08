package org.blackhuhu.commandsystem.Util.FileProcess;

import net.minecraft.resources.ResourceLocation;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FilePath;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;

import java.io.IOException;
import java.nio.file.Path;

public class BaseFiles {
    private final Path Builtin;
    private final Path Cache;
    private final Path Custom;
    private final Path KeyWords;

    public BaseFiles(){
        Builtin = LoadDataStorer.getBuiltinPath("");
        Cache = LoadDataStorer.getCachePath("");
        Custom = LoadDataStorer.getCustomPath("");
        KeyWords = LoadDataStorer.getKeyWordsPath("");
    }

    public static class BaseFilesClient extends BaseFiles {
        private final Path CustomGuiSetting;
        public BaseFilesClient(){
            super();
            CustomGuiSetting = FileLoader.getConfigPath(FilePath.CustomGuiSetting,"main.json");
            try {
                FileLoader.copyResourceToPath(CustomGuiSetting,
                        LoadDataStorer.Client.getResourceManager(),
                        ResourceLocation.tryBuild(CommandSystem.MODID,"custom_gui_setting/main.json"),
                        false);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
        public Path getCustomGuiSetting() {
            return CustomGuiSetting;
        }

    }


    public Path getBuiltin() {
        return Builtin;
    }

    public Path getCache() {
        return Cache;
    }

    public Path getCustom() {
        return Custom;
    }

    public Path getKeyWords() {
        return KeyWords;
    }


}
