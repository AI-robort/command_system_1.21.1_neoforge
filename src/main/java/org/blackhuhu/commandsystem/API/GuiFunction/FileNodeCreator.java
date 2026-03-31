package org.blackhuhu.commandsystem.API.GuiFunction;

import java.nio.file.Path;
//根节点建造接口
public interface FileNodeCreator<T extends NodeFile & Node> {
    T createRoot(Node parent, Path root, String fileName);
}
