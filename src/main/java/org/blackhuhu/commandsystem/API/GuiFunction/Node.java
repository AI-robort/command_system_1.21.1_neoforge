package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.util.List;
import java.util.Map;

/*
热重载工具接口，用于暴露内部存储的script、style数据，

 */
public interface Node {

    String getType();
    //子节点结构
    List<? extends Node> getChildren();

    //style数据
    Map<String, JsonElement> getProps();


}
