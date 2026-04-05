package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;

import java.util.Map;
import java.util.function.Function;

public interface Component {
    //初始化，这里的初始化组件是上级目录的渲染组件给本组件的画布位置
    void init(int x,int y,int w,int h);
    //是否可被渲染，该组件返回该组件内容是否该被渲染
    boolean canBeRender();
    //核心函数，负责获得组件值，该值层层递进，负责用于进行组件数值收集
    Map<String,String> getValue();
    //关闭函数，该函数必须释放
    void close();
    //节点props初始化，在修改props之后就要初始化一次
    void setProps(Map<String, JsonElement> newProps);
    void propsInit();
    //节点操作
    Node getSelfNode();
    /*
    释放节点，该方法会将满足条件的父子节点都清除，让它成为被释放节点，该节点可以被装入树节点中
     */
    boolean release(Function<Node,Boolean> releaseConditions);
    boolean isReleasedNode();
    boolean loadNewNode(Node newNode, Integer parentLocation);

}
