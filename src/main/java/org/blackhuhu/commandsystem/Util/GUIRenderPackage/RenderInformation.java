package org.blackhuhu.commandsystem.Util.GUIRenderPackage;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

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
     */
    public static class Layout{
        float x = 0;
        float y = 0;
        float w = 1;
        float h = 1;
        int maxWidth = Integer.MAX_VALUE;
        int maxHeight = Integer.MAX_VALUE;
        int minWidth = Integer.MIN_VALUE;
        int minHeight = Integer.MIN_VALUE;
        Anchor anchor = null;
    }

    /*
    组件行为，用于存储组件类型，事件执行方式以及字体颜色等效果
    usingComponent为渲染组件，该字段读取注册表进行组件初始化
    renderLocation的值为bottom、top、right、left、center这几个
    ，它的效果是无视layout的x,y,w,h数据将组件渲染到指定的画布位置
    上。
    color为内部文字渲染的颜色，如果有文字的话

     */
    public static class Style{
        BaseComponent usingComponent = null;
        Runnable action = null;
        int color = 0xFFFFFF;
        int backGroundColor = 0;
        List<Decoration> decorations;
    }
    /*
    Decoration是装饰性图片的位置，该位置的解析规则：
    如果键名为path，那么就读取电脑上的图片数据进行渲染
    如果为location，那么就读取模组内资源进行渲染
     */
    public static class Decoration {

        ResourceLocation texture;

        float x;
        float y;

        float width;
        float height;

    }
    /*
    画布系统，确定本组件绘制的画布大小，绘制的组件内容，是嵌套的核心
    left、right、top、bottom为画布距离渲染区域上下左右的距离

    components为子组件集合，用于进行子组件的初始化
     */
    public static class Canvas{
        float left = 0;
        float right = 0;
        float top = 0;
        float Bottom = 0;
        List<BaseComponent> components = new ArrayList<>();
    }

    /*
    gui绘制信息寄存，该信息用于实际渲染存储，每次init重新计算，避免render多次计算导致的性能下降，内部数据在运行时确定
    parentComponent为父组件，x,y,w,h是实际渲染的位置，每次初始化都要计算
     */
    public static class Computed{
        BaseComponent parentComponent = null;
        int x = 0;
        int y = 0;
        int w = 0;
        int h = 0;
    }
}
