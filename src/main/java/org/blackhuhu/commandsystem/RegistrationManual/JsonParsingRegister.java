package org.blackhuhu.commandsystem.RegistrationManual;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.DataStoreSystem.ControllerManager;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;
import org.blackhuhu.commandsystem.Util.FileProcess.SafeLoad;

import java.util.ArrayList;
import java.util.List;

public class JsonParsingRegister {
    /*
    注册列表的字符串，该字符串用于全项目的读取，同时该注册不分模组，
    作为通用的解析方法给所有模组使用
     */
    // ===================== 通用/基础常量 =====================
    public static final String X = "x";
    public static final String Y = "y";
    public static final String W = "w";
    public static final String H = "h";
    public static final String ROOT = "root";

    // ===================== Script 类相关常量 =====================
    public static final String Z_LAYER = "z_layer";
    public static final String MAX_WIDTH = "max_width";
    public static final String MAX_HEIGHT = "max_height";
    public static final String MIN_WIDTH = "min_width";
    public static final String MIN_HEIGHT = "min_height";
    public static final String ANCHOR = "anchor";
    public static final String BACKGROUND_COLOR = "background_color"; // 补充你注释中提到的背景色字段

    // ===================== Style 类相关常量 =====================
    public static final String ID = "id";
    public static final String USING_COMPONENT = "using_component";
    public static final String DECORATIONS = "decorations";
    public static final String ACTION =  "action";

    // ===================== Decoration 类相关常量 =====================
    public static final String TEXTURE = "texture";
    public static final String PATH = "path";          // 本地图片路径
    public static final String LOCATION = "location";  // 模组内资源路径

    // ===================== Template 类相关常量 =====================
    public static final String LEFT = "left";
    public static final String RIGHT = "right";
    public static final String TOP = "top";
    public static final String BOTTOM = "bottom";      // 注意你代码中变量名是 Bottom（大写B），JSON 键名统一用小写
    public static final String GUI_PATH = "gui_path";
    public static final String GUI_COMPONENTS = "gui_components";
    public static final String COMPONENTS = "components";

    public static void register() {

    }
    @OnlyIn(Dist.CLIENT)
    public static class clientRegister{
        public static void register(){

        }

    }
}
