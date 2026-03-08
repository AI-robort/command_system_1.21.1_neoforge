package org.blackhuhu.commandsystem.Util.FileProcess;

import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;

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
            CustomGuiSetting = LoadDataStorer.getCustomGuiSettingFile("main.json");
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
