package org.blackhuhu.commandsystem.Util.FileProcess;

import com.mojang.datafixers.util.Pair;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.JsonLoadUnit;

import java.nio.file.Path;
import java.util.*;

public class GUIFileIterator<T extends NodeFile & Node> implements Iterator<JsonLoadUnit> {


    public enum loadType{
        structure("structure"),
        style("style"),
        script("script"),
        nullLoad(null);
        final String thisType;
        loadType(String type){
            this.thisType = type;
        }
        public static loadType from(String type){
            for(loadType t : values()){
                if(Objects.equals(t.thisType,type)) return t;
            }
            return nullLoad;
        }
    }

    private Iterator<JsonLoadUnit> fileIterator;
    private final List<JsonLoadUnit> fileInformation;
    private final Deque<Iterator<JsonLoadUnit>> stack = new ArrayDeque<>();
    private Iterator<JsonLoadUnit> top_stack = Collections.emptyIterator();

    private loadType usingType = loadType.nullLoad;
    private JsonLoadUnit next;

    private boolean justFinishedLevel = false;

    private final T componentStorer;

    public GUIFileIterator(T fileNode) {
        this.componentStorer = fileNode;
        Path loadPath = fileNode.getFilePath();
        // 只依赖 NodeFile 接口
        this.fileInformation = FileLoader.readList(loadPath);
        if (this.fileInformation == null)  {
            this.fileIterator = Collections.emptyIterator();
            fileNode.setAvailable(false);
        }
        else {
            this.fileIterator = fileInformation.iterator();
            fileNode.setAvailable(true);
        }
    }

    public T getStorer() {
        return componentStorer;
    }

    @Override
    public boolean hasNext(){
        return (fileIterator != null && fileIterator.hasNext() ) || !stack.isEmpty();
    }

    @Override
    public JsonLoadUnit next(){
        while(true){
            justFinishedLevel = false;
            if(!stack.isEmpty()){
                Iterator<JsonLoadUnit> top = stack.peek();
                if (top.hasNext()){
                    next = top.next();
                    return next;
                }else {
                    justFinishedLevel = true;
                    return null;
                }
            }else if (top_stack.hasNext()){
                next = top_stack.next();
                return next;
            } else if(fileIterator.hasNext()){
                JsonLoadUnit block = fileIterator.next();
                usingType = loadType.from(block.type());
                List<JsonLoadUnit> children = block.children();
                if(children != null && !children.isEmpty()){
                    top_stack = children.iterator();
                }
                continue;
            }
            return null;
        }
    }

    public void pushToNextLevel(){
        if (haveChildren(next)) stack.push(next.children().iterator());
        else stack.push(Collections.emptyIterator());
    }
    private static boolean haveChildren(JsonLoadUnit unit){
        return unit.children() != null && !unit.children().isEmpty();
    }
    public void popToPreLevel(){
        if (!stack.isEmpty()) stack.pop();
    }
    public boolean justFinishedLevel() {
        return justFinishedLevel;
    }

    public void init() {
        // 重建主迭代器
        fileIterator = fileInformation.iterator();
        // 清空子节点栈
        stack.clear();
        // 重置状态
        usingType = loadType.nullLoad;
        next = null;
    }

    public loadType getUsingType(){
        return usingType;
    }
}
