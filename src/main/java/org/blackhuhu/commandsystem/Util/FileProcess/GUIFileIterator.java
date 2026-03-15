package org.blackhuhu.commandsystem.Util.FileProcess;

import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.JsonLoadUnit;

import java.nio.file.Path;
import java.util.*;

public class GUIFileIterator implements Iterator<JsonLoadUnit> {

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
    private int depth = 0;
    private int lastDepth = 0;
    private int parentFinished = 0;

    private loadType usingType = loadType.nullLoad;
    private JsonLoadUnit next;

    private final FileNodeComponent componentStorer;

    public GUIFileIterator( FileNodeComponent component){
        componentStorer = component;
        fileInformation = FileLoader.readList(component.getLoad_file_path());
        fileIterator = fileInformation.iterator();
    }

    public String getFileName(){
        return componentStorer.getLoad_file_name();
    }
    public FileNodeComponent getStorer(){
        return componentStorer;
    }

    @Override
    public boolean hasNext(){
        while(true){
            if(!stack.isEmpty()){
                Iterator<JsonLoadUnit> top = stack.peek();
                if(top.hasNext()){
                    JsonLoadUnit node = top.next();
                    List<JsonLoadUnit> children = node.children();
                    if(children != null && !children.isEmpty()) {
                        stack.push(children.iterator());
                        depth ++;
                    }
                    next = node;
                    return true;
                }
                stack.pop();
                depth --;
                continue;
            }
            if(fileIterator.hasNext()){
                JsonLoadUnit block = fileIterator.next();
                usingType = loadType.from(block.type());
                List<JsonLoadUnit> children = block.children();
                if(children != null && !children.isEmpty()){
                    stack.push(children.iterator());
                    depth = 1;
                }
                continue;
            }
            return false;
        }
    }

    @Override
    public JsonLoadUnit next(){
        if(!hasNext()) return null;
        int currentDepth = depth;
        parentFinished = Math.max(0, lastDepth - currentDepth);
        lastDepth = currentDepth;
        return next;
    }
    public int parentFinishedCount(){
        return parentFinished;
    }

    public void init() {
        // 重建主迭代器
        fileIterator = fileInformation.iterator();
        // 清空子节点栈
        stack.clear();
        // 重置状态
        depth = 0;
        lastDepth = 0;
        parentFinished = 0;
        usingType = loadType.nullLoad;
        next = null;
    }

    public loadType getUsingType(){
        return usingType;
    }
}
