package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.API.GuiFunction.CustomFunction;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/*
组件基类，该类的作用是作为顶层类管理内部类具体行为
它会保存自己的父节点，与所有的子节点，并且记录点击
左右键的行为。
 */
public abstract class BaseComponent implements Component, Node {
    //装载函数，用来进行自动注册的接口
    @FunctionalInterface
    public interface ComponentBuilder<T extends BaseComponent> {
        T build(
                BaseComponent parent,
                RenderInformation.LoadInformation jsonType
        );
    }

    protected List<BaseComponent> structure = new ArrayList<>();
    protected Map<String, JsonElement> style = new HashMap<>();
    protected Map<String, JsonElement> StyleCache = new HashMap<>();
    protected FileNodeComponent associationFile = null;

    public void addStructure(BaseComponent component) {
        if (component != null) structure.add(component);
    }
    public void addStyle(String keyName, JsonElement element) {
        if (keyName != null && element != null) style.put(keyName, element);
    }
    public void addStyle( Map<String, JsonElement> styles) {
        if (styles != null ) style.putAll(styles);
    }
    public BaseComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations){
        if (parent_component != null) parent_component.addStructure(this);

    }
    public void setAssociationFile(FileNodeComponent file){
        this.associationFile = file;
    }
    public void UpData(String type,Map<String,Object> props){

    }

    @Override
    public void close(){
        for (BaseComponent component:  this.structure){
            component.close();
        }
    }
}
