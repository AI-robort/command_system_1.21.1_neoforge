package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Util.DataUtil.ListMapping;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;
import org.blackhuhu.commandsystem.Util.FileStructure.JsonLoadUnit;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
                RenderInformation.RenderInformationType jsonType
        );
    }

    protected BaseComponent parentComponent;
    protected ListMapping<BaseComponent> children = new ListMapping<>();
    protected Path loadingPath;

    public static BaseComponent createComponentFactory(
            BaseComponent parent_component,
            Path BaseLoadPlace)
    {
        List<JsonLoadUnit> components = FileLoader.readList(BaseLoadPlace);

        return null;


    }



    public BaseComponent(BaseComponent parent_component, RenderInformation.RenderInformationType build_informations){

    }


}
