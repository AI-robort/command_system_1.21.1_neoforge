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
// --------------- 浮点型字段解析 ---------------
        ComponentManager.JSONParsing.register(X, json -> json.has(X) ? json.get(X).getAsFloat() : null);
        ComponentManager.JSONParsing.register(Y, json -> json.has(Y) ? json.get(Y).getAsFloat() : null);
        ComponentManager.JSONParsing.register(W, json -> json.has(W) ? json.get(W).getAsFloat() : null);
        ComponentManager.JSONParsing.register(H, json -> json.has(H) ? json.get(H).getAsFloat() : null);
        ComponentManager.JSONParsing.register(LEFT, json -> json.has(LEFT) ? json.get(LEFT).getAsFloat() : null);
        ComponentManager.JSONParsing.register(RIGHT, json -> json.has(RIGHT) ? json.get(RIGHT).getAsFloat() : null);
        ComponentManager.JSONParsing.register(TOP, json -> json.has(TOP) ? json.get(TOP).getAsFloat() : null);
        ComponentManager.JSONParsing.register(BOTTOM, json -> json.has(BOTTOM) ? json.get(BOTTOM).getAsFloat() : null);

        // --------------- 整型字段解析 ---------------
        ComponentManager.JSONParsing.register(Z_LAYER, json -> json.has(Z_LAYER) ? json.get(Z_LAYER).getAsInt() : null);
        ComponentManager.JSONParsing.register(MAX_WIDTH, json -> json.has(MAX_WIDTH) ? json.get(MAX_WIDTH).getAsInt() : null);
        ComponentManager.JSONParsing.register(MAX_HEIGHT, json -> json.has(MAX_HEIGHT) ? json.get(MAX_HEIGHT).getAsInt() : null);
        ComponentManager.JSONParsing.register(MIN_WIDTH, json -> json.has(MIN_WIDTH) ? json.get(MIN_WIDTH).getAsInt() : null);
        ComponentManager.JSONParsing.register(MIN_HEIGHT, json -> json.has(MIN_HEIGHT) ? json.get(MIN_HEIGHT).getAsInt() : null);
        ComponentManager.JSONParsing.register(BACKGROUND_COLOR, json -> json.has(BACKGROUND_COLOR) ? json.get(BACKGROUND_COLOR).getAsInt() : null);

        // --------------- Anchor枚举解析 ---------------
        ComponentManager.JSONParsing.register(ANCHOR, json -> {
            if (!json.has(ANCHOR)) return null;
            String anchorStr = json.get(ANCHOR).getAsString();
            try {
                // 兼容JSON中小写/下划线格式，转为枚举大写格式
                return RenderInformation.Anchor.valueOf(anchorStr.toUpperCase().replace("_", ""));
            } catch (IllegalArgumentException e) {
                return null; // 解析失败返回null，由get方法返回默认值
            }
        });

        // --------------- 字符串字段解析 ---------------
        ComponentManager.JSONParsing.register(ID, json -> json.has(ID) ? json.get(ID).getAsString() : null);
        // --------------- map字段解析 ---------------
    }
    @OnlyIn(Dist.CLIENT)
    public static class clientRegister{
        public static void register(){
            ComponentManager.JSONParsing.register(USING_COMPONENT, json -> json.has(USING_COMPONENT) ? json.get(USING_COMPONENT).getAsString() : null);
            ComponentManager.JSONParsing.register(DECORATIONS, json ->
                    json.has(DECORATIONS) && json.get(DECORATIONS).isJsonArray()
                            ? SafeLoad.clientLoad.decorationSafe(json.getAsJsonArray(DECORATIONS))
                            : null
            );
            ComponentManager.JSONParsing.register(
                    COMPONENTS,
                    json -> {
                        List<JsonObject> result = new ArrayList<>();
                        /*
                         * 2. gui_components
                         */
                        if (json.has(GUI_COMPONENTS))
                        {
                            JsonElement element = json.get(GUI_COMPONENTS);

                            if (element.isJsonArray())
                            {
                                JsonArray array = element.getAsJsonArray();

                                for (JsonElement e : array)
                                {
                                    if (e.isJsonObject()) result.add(e.getAsJsonObject());
                                }
                            }
                        }

                        /*
                         * 3. gui_path
                         */
                        if (json.has(GUI_PATH))
                        {
                            JsonElement element = json.get(GUI_PATH);

                            if (element.isJsonArray())
                            {
                                JsonArray pathArray = element.getAsJsonArray();

                                for (JsonElement e : pathArray)
                                {
                                    if (!e.isJsonPrimitive()) continue;

                                    String path = e.getAsString();

                                    JsonObject fileJson = FileLoader.readObject(ControllerManager.Client.getUsingPackPath(path));

                                    result.add(fileJson);
                                }
                            }
                        }

                        return result.isEmpty() ? null : result;
                    }
            );

            ComponentManager.JSONParsing.register(ACTION, json ->
                    json.has(ACTION) && json.get(ACTION).isJsonObject()
                            ? SafeLoad.clientLoad.actionSafe(json.getAsJsonObject(ACTION))
                            : null
            );

            ComponentManager.JSONParsing.register(TEXTURE, json -> {
                String location = json.has(LOCATION) ? json.get(LOCATION).getAsString() : null;
                String path = json.has(PATH) ? json.get(PATH).getAsString() : null;
                return SafeLoad.clientLoad.ImageSafe(path, location);
            });
        }

    }
}
