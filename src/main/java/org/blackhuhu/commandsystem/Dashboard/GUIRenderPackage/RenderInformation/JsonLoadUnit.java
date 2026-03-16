package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation;

import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;

public record JsonLoadUnit(
        String type,
        Map<String,JsonElement> props,
        List<JsonLoadUnit> children
) {}
