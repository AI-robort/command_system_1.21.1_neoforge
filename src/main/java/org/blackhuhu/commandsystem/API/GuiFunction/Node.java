package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/*
节点接口，用于暴露内部的type、propos以及树结构信息。
同时每个节点都必须保留自己是从哪个文件节点中带出来的
用于热更新。
由于虚拟节点不需要节点的更新，因此不给add之类的节点
操作方法
 */
public interface Node {
    //获得节点类型
    String getType();
    //获得节点细节
    Map<String, JsonElement> getProps();
    //树结构数据获得
    Node getParent();
    List<? extends Node> getChildren();
    List<Integer> getChildren(Function<Node,Boolean> queryConditions);
    //获取关联文件节点信息，该信息用作标识该节点是从哪个文件节点中读取生成，可用于热重载
    NodeFile getAssociationFile();
    void setAssociationFile(NodeFile associationFile);
}
