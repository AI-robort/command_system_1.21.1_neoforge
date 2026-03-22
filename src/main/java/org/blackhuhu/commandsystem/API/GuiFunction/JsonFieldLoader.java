package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RunnableKey;

import java.util.Map;

@FunctionalInterface
public interface JsonFieldLoader {
    void load(String type, Map<String, ?> props, RunnableKey component);
}