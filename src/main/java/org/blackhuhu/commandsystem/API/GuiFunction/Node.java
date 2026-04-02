package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData.FileVNode;

import java.util.List;
import java.util.Map;

/*
热重载工具接口，用于暴露内部存储的script、style数据，

 */
public interface Node {
    String getType();
    //子节点结构
    List<? extends Node> getChildren();
    Node getParent();
    void addChildren(Node node);
    //style数据
    Map<String, JsonElement> getProps();
    //获取关联文件节点信息，该信息用作标识该节点是从哪个文件节点中读取生成，可用于热重载
    NodeFile getAssociationFile();
    void setAssociationFile(NodeFile associationFile);
    //释放节点，该方法会将节点的父子节点都清除，让它成为被释放节点，该节点可以被装入树节点中
    boolean release(NodeFile associationFile);
    boolean isReleasedNode();

}
