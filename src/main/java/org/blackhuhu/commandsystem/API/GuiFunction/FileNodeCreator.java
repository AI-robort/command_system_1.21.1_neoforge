package org.blackhuhu.commandsystem.API.GuiFunction;

import java.nio.file.Path;

public interface FileNodeCreator<T extends NodeFile & Node> {
    T createRoot(Node parent, Path root, String fileName);
}
