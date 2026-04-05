package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.Util.MyMath;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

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

    private final List<BaseComponent> children = new ArrayList<>();
    private final Map<String, JsonElement> props;
    private final String type;
    protected final Path root;

    protected boolean haveRelease = false;

    @Override
    public String getType(){return type;}

    @Override
    public List<BaseComponent> getChildren() {return children;}

    @Override
    public List<Integer> getChildren(Function<Node, Boolean> queryConditions) {
        List<Integer> result = new ArrayList<>();
        if (this.children.isEmpty()) return result;
        for (int i = 0; i < this.children.size(); i++) {
            Node child = this.children.get(i);
            if (queryConditions.apply(child)) result.add(i);
        }
        return result;
    }

    @Override
    public Map<String, JsonElement> getProps() {return props;}

    protected Map<String, JsonElement> StyleCache = new HashMap<>();

    protected NodeFile associationFile = null;
    protected BaseComponent parent;

    protected void addStyle(String keyName, JsonElement element) {
        if (keyName != null && element != null) StyleCache.put(keyName, element);
    }
    protected void addStyle( Map<String, JsonElement> styles) {
        if (styles != null ) StyleCache.putAll(styles);
    }
    public BaseComponent(BaseComponent parent, RenderInformation.LoadInformation build_informations){
        this.parent = parent;
        if (parent != null) parent.getChildren().add(this);
        RegisterComponent annotation = getClass().getAnnotation(RegisterComponent.class);
        this.type = annotation != null ? annotation.name() : "unknown";
        this.props = new HashMap<>(build_informations.props());
        this.root = build_informations.root();
    }
    @Override
    public BaseComponent getParent(){
        return this.parent;
    }

    @Override
    public abstract void propsInit();

    @Override
    public boolean canBeRender() {
        return false;
    }

    @Override
    public Map<String, String> getValue() {
        return Map.of();
    }


    @Override
    public NodeFile getAssociationFile() {
        return associationFile;
    }

    @Override
    public void setAssociationFile(NodeFile associationFile) {
        this.associationFile = associationFile;
    }


    @Override
    public void close(){
        for (BaseComponent component:  this.children) component.close();
        this.children.clear();
        this.props.clear();
    }

    @Override
    public void setProps(Map<String, JsonElement> newProps) {
        // 只保留 newProps 中存在的键，相当于移除了 difference_keys
        props.keySet().retainAll(newProps.keySet());
        // 再添加/更新 newProps 中的值
        props.putAll(newProps);
        this.propsInit();
    }

    @Override
    public Node getSelfNode() {
        return this;
    }

    @Override
    public boolean release(Function<Node, Boolean> releaseConditions) {
        if (releaseConditions == null) return false;
        // 如果当前节点命中,开始释放
        if (releaseConditions.apply(this)) {
            this.parent = null;
            for (int i = children.size() - 1;i >= 0; i--){
                BaseComponent component = children.get(i);
                if (component.release(releaseConditions)) {
                    children.remove(i);
                }
            }
            this.haveRelease = true;
            return true;
        }else return false;
    }

    @Override
    public boolean isReleasedNode() {
        return this.haveRelease;
    }

    @Override
    public boolean loadNewNode(Node newNode, Integer childrenLocation) {
        if (!(newNode instanceof BaseComponent component)) return false;
        if (!component.haveRelease) return false;
        // 根据位置决定添加或替换
        if (childrenLocation == null || childrenLocation == children.size()) {
            children.add(component);
        } else if (childrenLocation >= 0 && childrenLocation < children.size()) {
            children.set(childrenLocation, component);
        } else {
            return false; // 位置无效
        }
        // 统一设置父节点和释放标记
        component.parent = this;
        component.haveRelease = false;
        return true;
    }
}
