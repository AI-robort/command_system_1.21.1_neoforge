package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Util.DataUtil.ListMapping;
import org.blackhuhu.commandsystem.Util.FileProcess.JsonLoader;

import java.nio.file.Path;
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
                RenderInformation.RenderInformationType jsonType
        );
    }

    protected BaseComponent parentComponent;
    protected ListMapping<BaseComponent> children = new ListMapping<>();

    public static BaseComponent createComponentFactory(
            BaseComponent parent_component,
            Path loadJson,
            JsonObject build_information)
    {
        RenderInformation.RenderInformationType build_informations =
                JsonLoader.renderInformationType(build_information);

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
                        build_informations.Template(),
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



    public BaseComponent(BaseComponent parent_component, RenderInformation.RenderInformationType build_informations){

    }


}
