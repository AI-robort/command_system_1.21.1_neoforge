package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
文件节点接口，需要存script、style这些文件数据内的东西。
同时还有返回文件节点读取路径、节点是否可用这些数据。
以及内部还需要存储该文件节点的的所有子节点索引
 */
public interface NodeFile {

    Map<String, Map<String, JsonElement>> getScript();

    Map<String, Map<String, JsonElement>> getStyle();

    Path getFilePath();

    Path getRoot();

    boolean isAvailable();

    void setAvailable(boolean available);

    Map<String, Set<Node>> getTreeNodeList();

}