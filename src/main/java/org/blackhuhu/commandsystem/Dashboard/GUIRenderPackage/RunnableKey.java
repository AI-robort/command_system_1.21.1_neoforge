package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;

import java.util.Map;

//用于装载组件内script、style键的容器，可用于函数运作
public record RunnableKey(Map<String, Map<String, JsonElement>> componentDetail){}
