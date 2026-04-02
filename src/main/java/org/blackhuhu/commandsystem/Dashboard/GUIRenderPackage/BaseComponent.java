package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Path;
import java.util.*;

/*
组件基类，该类的作用是作为顶层类管理内部类具体行为
它会保存自己的父节点，与所有的子节点，并且记录点击
左右键的行为。
 */
public abstract class BaseComponent implements Component, Node {
    //装载函数，用来进行自动注册的接口
    @FunctionalInterface
    public interface NodeFactory<T extends BaseComponent> {
        T build(
                BaseComponent parent,
                RenderInformation.LoadInformation jsonType
        );
    }

    private final List<BaseComponent> structure = new ArrayList<>();
    private final Map<String, JsonElement> props;
    private final String type;
    protected final Path root;

    @Override
    public String getType(){return type;}

    @Override
    public List<BaseComponent> getChildren() {return structure;}

    @Override
    public Map<String, JsonElement> getProps() {return props;}


    protected Map<String, JsonElement> StyleCache = new HashMap<>();

    protected NodeFile associationFile = null;
    protected BaseComponent parent_component;

    private void addStructure(BaseComponent component) {
        if (component != null) structure.add(component);
    }
    protected void addStyle(String keyName, JsonElement element) {
        if (keyName != null && element != null) StyleCache.put(keyName, element);
    }
    protected void addStyle( Map<String, JsonElement> styles) {
        if (styles != null ) StyleCache.putAll(styles);
    }
    public BaseComponent(BaseComponent parent_component, RenderInformation.LoadInformation build_informations){
        this. parent_component = parent_component;
        if (parent_component != null) parent_component.addStructure(this);
        RegisterComponent annotation = getClass().getAnnotation(RegisterComponent.class);
        this.type = annotation != null ? annotation.name() : "unknown";
        this.props = new HashMap<>(build_informations.props());
        this.root = build_informations.root();
    }
    @Override
    public BaseComponent getParent(){
        return this.parent_component;
    }

    @Override
    public abstract void propsInit();


    @Override
    public NodeFile getAssociationFile() {
        return associationFile;
    }

    @Override
    public void setAssociationFile(NodeFile associationFile) {
        this.associationFile = associationFile;
    }

    @Override
    public void addChildren(Node node) {

    }



    @Override
    public boolean release(NodeFile associationFile) {
        if (this.associationFile != associationFile) return false;
        this.parent_component = null;
        // 递归释放子节点
        if (!this.structure.isEmpty()) {
            this.structure.forEach(child -> {
                if (child != null) child.release(associationFile);
            });
            this.structure.clear();
        }
        return true;
    }

    @Override
    public boolean isReleasedNode() {
        return this.parent_component == null && this.structure.isEmpty();
    }

    @Override
    public void close(){
        for (BaseComponent component:  this.structure) component.close();
        this.structure.clear();
        this.props.clear();
    }
}
