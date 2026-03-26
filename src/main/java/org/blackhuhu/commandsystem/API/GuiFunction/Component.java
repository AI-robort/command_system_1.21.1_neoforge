package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;

import java.util.Map;

public interface Component {
    //初始化，这里的初始化组件是上级目录的渲染组件给本组件的画布位置
    void init(int x,int y,int w,int h);
    //是否可被渲染，该组件返回该组件内容是否该被渲染
    boolean canBeRender();
    //获得上级组件，该组件返回的是自身组件的父节点

    //核心函数，负责获得组件值，该值层层递进，负责用于进行组件数值收集
    Map<String,String> getValue();

    void componentMethodInit(Map<String, JsonElement> props);

    void close();


}
