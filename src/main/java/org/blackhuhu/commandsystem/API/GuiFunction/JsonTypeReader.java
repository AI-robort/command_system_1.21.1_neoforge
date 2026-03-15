package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

@FunctionalInterface
public interface JsonTypeReader<T> {
    T read(JsonElement element, T defaultValue);
}
