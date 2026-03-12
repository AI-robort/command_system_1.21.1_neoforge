package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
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
public abstract class BaseComponent implements Component {
    //装载函数，用来进行自动注册的接口
    @FunctionalInterface
    public interface ComponentBuilder<T extends BaseComponent> {
        T build(
                BaseComponent parent,
                RenderInformation.LoadInformation jsonType
        );
    }

    protected List<BaseComponent> structure = new ArrayList<>();

    public void addStructure(BaseComponent component) {
        if (component != null) structure.add(component);
    }
    protected Map<String, JsonElement> style = new HashMap<>();

    public void addStyle(String keyName, JsonElement element) {
        if (keyName != null && element != null) style.put(keyName, element);
    }
    public void addStyle( Map<String, JsonElement> styles) {
        if (styles != null ) style.putAll(styles);
    }

    protected Map<String, Function<?, ?>> functionLoad = new HashMap<>();

    public void addFunction(String name, Function<?, ?> function) {
        if (name != null && function != null) functionLoad.put(name, function);
    }

    public void addFunction(Map<String,Function<?, ?>> functions){
        if (functions != null) functionLoad.putAll(functions);
    }

    protected Map<String, List<String>> events = new HashMap<>();

    public void addEvent(String eventName, String functionName) {
        if (eventName == null || functionName == null) return;
        events.computeIfAbsent(eventName, k -> new ArrayList<>()).add(functionName);
    }

    public void addEvent(String eventName, List<String> functionNames) {
        if (eventName == null || functionNames == null) return;
        events.computeIfAbsent(eventName, k -> new ArrayList<>()).addAll(functionNames);
    }

    public BaseComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations){

    }



}
