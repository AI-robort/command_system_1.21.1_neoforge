package org.blackhuhu.commandsystem.DataStoreSystem;

import org.blackhuhu.commandsystem.CommandSystem;

import java.nio.file.Path;

public class ControllerManager {

    public static class Client{
        //TODO 记得改注册位置的组件读取方法的读取函数。
        private static final Path usingPackPath = CommandSystem.ConfigPath.resolve("custom").resolve("empty");

        public static Path getUsingPackPath(String path){
            return usingPackPath.resolve(path);
        }




    }
}
