package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentManager;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Util.CheckUtil.ErrorReporter;
import org.blackhuhu.commandsystem.Util.FileProcess.ImageResource;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/*
渲染数据存储，字段名和字段支持字段如下：
 */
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
       Decoration是装饰性图片的位置，该位置的解析规则：
       如果键名为path，那么就读取电脑上的图片数据进行渲染
       如果为location，那么就读取模组内资源进行渲染
       要注意，该字段在图像会处在组件渲染最顶层，也就是说最低级的0级也会渲染在子组件上面
        */
    public static class Decoration {

        private final CompletableFuture<ImageResource> resource;
        private final int zLayer;

        public ComputedLocation locationCache = new ComputedLocation();

        public Decoration(JsonObject readInformation){
//            this.resource =  ComponentManager.JSONStyle.get(JsonParsingRegister.TEXTURE, readInformation, ImageResource.loadAsync(Objects.requireNonNull(ResourceLocation.tryBuild(CommandSystem.MODID, "textures/empty.png"))));
//            this.zLayer = ComponentManager.JSONStyle.get(JsonParsingRegister.Z_LAYER, readInformation, 0);

            this.resource =ImageResource.loadAsync(Objects.requireNonNull(ResourceLocation.tryBuild(CommandSystem.MODID, "textures/empty.png")));  //ComponentManager.JSONStyle.get(JsonParsingRegister.TEXTURE, readInformation, ImageResource.loadAsync(Objects.requireNonNull(ResourceLocation.tryBuild(CommandSystem.MODID, "textures/empty.png"))));
            this.zLayer = 0; //ComponentManager.JSONStyle.get(JsonParsingRegister.Z_LAYER, readInformation, 0);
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

    //构建节点的信息，root代表读取的数据根路径，props是节点的细节
    public record LoadInformation(
            Path root,
            Map<String, JsonElement> props
    ){}
}
