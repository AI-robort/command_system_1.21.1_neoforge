package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;

import java.util.HashMap;
import java.util.Map;

public class ScriptLoader {
    public static void common(String type, Map<String, JsonElement> props, Map<String, Map<String, JsonElement>> component){
        Map<String, JsonElement> map = component.computeIfAbsent(type,k -> new HashMap<>());
        map.putAll(props);
    }




}
