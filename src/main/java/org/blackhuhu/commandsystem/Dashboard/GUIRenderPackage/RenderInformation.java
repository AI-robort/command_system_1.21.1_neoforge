package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Util.CheckUtil.ErrorReporter;
import org.blackhuhu.commandsystem.Util.FileProcess.ImageResource;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class RenderInformation {
    public enum Anchor {

        TOP_LEFT,
        TOP,
        TOP_RIGHT,

        LEFT,
        CENTER,
        RIGHT,

        BOTTOM_LEFT,
        BOTTOM,
        BOTTOM_RIGHT

    }
    /*
    确定本组件的渲染位置、渲染大小以及装饰组件的读取
    位置x,y,w,h解析规则：当数据小于等于1大于0时按照比例读取，大于1按像素取整读取，小于0按错误数据丢弃。
    backGroundColor用于进行背景颜色的绘制，
    ancher是强制渲染位置，该数据不为null的时候会强制接管x,y让整个渲染框放在符合位置的区域
    zLayer渲染层级，用于同级别子组件确定渲染顺序，数值越大层渲染越靠顶层
     */
    public static class Layout{
        private final int zLayer;
        private final float x ;
        private final float y ;
        private final float w ;
        private final float h;
        private final int maxWidth ;
        private final int maxHeight ;
        private final int minWidth ;
        private final int minHeight;
        private final Anchor anchor;

        public ComputedLocation locationCache = new ComputedLocation();

        public Layout(JsonObject readInformation){
            this.zLayer = ComponentManager.JSONParsing.get(JsonParsingRegister.Z_LAYER,readInformation,0);
            this.x = ComponentManager.JSONParsing.get(JsonParsingRegister.X, readInformation, 0.0f);
            this.y = ComponentManager.JSONParsing.get(JsonParsingRegister.Y, readInformation, 0.0f);
            this.w = ComponentManager.JSONParsing.get(JsonParsingRegister.W, readInformation, 0.0f);
            this.h = ComponentManager.JSONParsing.get(JsonParsingRegister.H, readInformation, 0.0f);

            // 读取最大/最小宽高（覆盖默认值）
            this.maxWidth = ComponentManager.JSONParsing.get(JsonParsingRegister.MAX_WIDTH, readInformation, Integer.MAX_VALUE);
            this.maxHeight = ComponentManager.JSONParsing.get(JsonParsingRegister.MAX_HEIGHT, readInformation, Integer.MAX_VALUE);
            this.minWidth = ComponentManager.JSONParsing.get(JsonParsingRegister.MIN_WIDTH, readInformation, Integer.MIN_VALUE);
            this.minHeight = ComponentManager.JSONParsing.get(JsonParsingRegister.MIN_HEIGHT, readInformation, Integer.MIN_VALUE);

            // 读取Anchor枚举（默认null）
            this.anchor = ComponentManager.JSONParsing.get(JsonParsingRegister.ANCHOR, readInformation, null);
        }

        // Getter方法（按需补充）
        public int getzLayer() { return zLayer; }
        public float getX() { return x; }
        public float getY() { return y; }
        public float getW() { return w; }
        public float getH() { return h; }
        public int getMaxWidth() { return maxWidth; }
        public int getMaxHeight() { return maxHeight; }
        public int getMinWidth() { return minWidth; }
        public int getMinHeight() { return minHeight; }
        public Anchor getAnchor() { return anchor; }
    }

    /*
    组件行为，用于存储组件类型，事件执行方式以及字体颜色等效果
    usingComponent为渲染组件，该字段读取注册表进行组件初始化
    backGroundColor背景颜色组件，该字段用于进行背景颜色的确定
     */
    public static class Style{
        private final String ID;
        private final String usingComponent ;
        private final int backGroundColor ;
        private final List<Decoration> decorations;;
        private final Map<String,String> Action ;

        public Style(JsonObject readInformation){
// 读取基础字段
            this.ID = ComponentManager.JSONParsing.get(JsonParsingRegister.ID, readInformation, "");
            this.backGroundColor = ComponentManager.JSONParsing.get(JsonParsingRegister.BACKGROUND_COLOR, readInformation, 0);

            // 读取usingComponent（根据注册表初始化，这里留扩展入口）
            this.usingComponent = ComponentManager.JSONParsing.get(JsonParsingRegister.USING_COMPONENT, readInformation, "");

            // 读取decorations数组并初始化Decoration列表
            this.decorations = ComponentManager.JSONParsing.get(JsonParsingRegister.DECORATIONS,readInformation, new ArrayList<>());

            this.Action =  ComponentManager.JSONParsing.get(JsonParsingRegister.ACTION,readInformation,new HashMap<>());
        }
        // Getter方法
        public String getID() { return ID; }
        public String getUsingComponent() { return usingComponent; }
        public int getBackGroundColor() { return backGroundColor; }
        public List<Decoration> getDecorations() { return decorations; }
        public Map<String,String> getAction() {return Action;};

    }
    /*
    Decoration是装饰性图片的位置，该位置的解析规则：
    如果键名为path，那么就读取电脑上的图片数据进行渲染
    如果为location，那么就读取模组内资源进行渲染
    要注意，该字段在图像会处在组件渲染最顶层，也就是说最低级的0级也会渲染在子组件上面
     */
    public static class Decoration {

        private final CompletableFuture<ImageResource> resource;
        private final int zLayer;
        private final float x;
        private final float y;

        private final float w;
        private final float h;

        public ComputedLocation locationCache = new ComputedLocation();

        public Decoration(JsonObject readInformation){
            this.resource =  ComponentManager.JSONParsing.get(JsonParsingRegister.TEXTURE, readInformation, ImageResource.loadAsync(Objects.requireNonNull(ResourceLocation.tryBuild(CommandSystem.MODID, "textures/empty.png"))));
            this.zLayer = ComponentManager.JSONParsing.get(JsonParsingRegister.Z_LAYER, readInformation, 0);
            this.x = ComponentManager.JSONParsing.get(JsonParsingRegister.X, readInformation, 0.0f);
            this.y = ComponentManager.JSONParsing.get(JsonParsingRegister.Y, readInformation, 0.0f);
            this.w = ComponentManager.JSONParsing.get(JsonParsingRegister.W, readInformation, 0.0f);
            this.h = ComponentManager.JSONParsing.get(JsonParsingRegister.H, readInformation, 0.0f);
        }
        // Getter方法
        public ResourceLocation getTexture() {
            try {
                return resource.get().getTextureLocation();
            }catch (Exception e){
                ErrorReporter.log("获取渲染图片失败",e,false);
                return null;
            }
        }
        public int getzLayer() { return zLayer; }
        public float getX() { return x; }
        public float getY() { return y; }
        public float getW() { return w; }
        public float getH() { return h; }

    }
    /*
    画布系统，确定本组件绘制的画布大小，绘制的组件内容，是嵌套的核心
    left、right、top、bottom为画布距离渲染区域上下左右的距离

    components为子组件集合，用于进行子组件的初始化
     */
    public static class Canvas{
        private float left = 0;
        private float right = 0;
        private float top = 0;
        private float bottom = 0;
        public ComputedLocation locationCache = new ComputedLocation();
        private final List<BaseComponent> components = new ArrayList<>();

        public Canvas(JsonObject readInformation){
            // 读取画布边距
            this.left = ComponentManager.JSONParsing.get(JsonParsingRegister.LEFT, readInformation, 0.0f);
            this.right = ComponentManager.JSONParsing.get(JsonParsingRegister.RIGHT, readInformation, 0.0f);
            this.top = ComponentManager.JSONParsing.get(JsonParsingRegister.TOP, readInformation, 0.0f);
            this.bottom = ComponentManager.JSONParsing.get(JsonParsingRegister.BOTTOM, readInformation, 0.0f);

        }
        // Getter方法
        public float getLeft() { return left; }
        public float getRight() { return right; }
        public float getTop() { return top; }
        public float getBottom() { return bottom; }
        public List<BaseComponent> getComponents() { return components; }
        public <T extends BaseComponent> void addComponents(T component){this.components.add(component);}
    }

    /*
    gui绘制信息寄存，该信息用于实际渲染存储，每次init重新计算，避免render多次计算导致的性能下降，内部数据在运行时确定
    parentComponent为父组件，x,y,w,h是实际渲染的位置，每次初始化都要计算
     */
    public static class ComputedLocation{
        public int x = 0;
        public int y = 0;
        public int w = 0;
        public int h = 0;
    }
}
