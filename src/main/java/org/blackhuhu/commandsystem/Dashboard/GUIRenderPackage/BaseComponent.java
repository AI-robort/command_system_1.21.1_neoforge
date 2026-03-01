package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Util.FileProcess.JsonLoad;

import java.util.ArrayList;
import java.util.List;

/*
组件基类，该类的作用是作为顶层类管理内部类具体行为
它会保存自己的父节点，与所有的子节点，并且记录点击
左右键的行为。
 */
public abstract class BaseComponent implements Component {
    @FunctionalInterface
    public interface ComponentBuilder<T extends BaseComponent> {
        T build(
                BaseComponent parent,
                JsonLoad.RenderInformationType jsonType
        );
    }

    protected BaseComponent parentComponent;

    public static BaseComponent createComponentFactory(
            BaseComponent parent_component,
            JsonObject build_information)
    {
        JsonLoad.RenderInformationType build_informations =
                JsonLoad.renderInformationType(build_information);

        String actualUsageComponent =
                ComponentManager.JSONParsing.get(
                        JsonParsingRegister.USING_COMPONENT,
                        build_informations.Style(),
                        "default_Component"
                );

        BaseComponent this_component =
                ComponentManager.componentRegistration.create(
                        actualUsageComponent,
                        parent_component,
                        build_informations
                );

        List<JsonObject> canvasComponents =
                ComponentManager.JSONParsing.get(
                        JsonParsingRegister.COMPONENTS,
                        build_informations.Canvas(),
                        new ArrayList<>()
                );

//        if (canvasComponents != null)
//        {
//            for (JsonObject childJson : canvasComponents)
//            {
//                BaseComponent childComponent = createComponentFactory(this_component, childJson);
//                if (childComponent != null) this_component.addComponent(childComponent);
//            }
//        }

        return this_component;
    }

//    protected final RenderInformation.Layout layout;
//    protected final RenderInformation.Style style;
//    protected final RenderInformation.Canvas canvas;

    public BaseComponent(BaseComponent parent_component,JsonLoad.RenderInformationType build_informations){
//        this.parentComponent = parent_component;
//        this.layout = new RenderInformation.Layout(build_informations.Layout());
//        this.style = new RenderInformation.Style(build_informations.Style());
//        this.canvas = new RenderInformation.Canvas(build_informations.Canvas());
    }

//    public <T extends BaseComponent> void addComponent(T cildCompent){
//        canvas.addComponents(cildCompent);
//    }
//
//    public List<BaseComponent> getComponentsJsonObject(){
//        return canvas.getComponents();
//    }



}
