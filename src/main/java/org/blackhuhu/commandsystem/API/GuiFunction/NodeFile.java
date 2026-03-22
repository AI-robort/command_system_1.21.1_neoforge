package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.nio.file.Path;
import java.util.Map;

public interface NodeFile {

    Map<String, Map<String, JsonElement>> getScript();

    Map<String, Map<String, JsonElement>> getStyle();

    Path getFilePath();

    boolean isAvailable();

    void setAvailable(boolean available);

}