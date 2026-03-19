package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.util.Map;

@FunctionalInterface
public interface JsonFieldLoader {
    void load(String type, Map<String, ?> props, Map<String, Map<String, JsonElement>> component);
}