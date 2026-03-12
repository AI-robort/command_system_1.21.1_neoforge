package org.blackhuhu.commandsystem.Util.FileProcess;

import com.mojang.datafixers.util.Pair;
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

    private final Iterator<JsonLoadUnit> fileIterator;
    private final Deque<Iterator<JsonLoadUnit>> stack = new ArrayDeque<>();
    private int depth = 0;
    private int lastDepth = 0;
    private int parentFinished = 0;

    private loadType usingType = loadType.nullLoad;
    private JsonLoadUnit next;

    private final String fileName;

    public GUIFileIterator(Path root, FileNodeComponent component){
        fileName = component.getLoad_file_name();
        List<JsonLoadUnit> fileInformation = FileLoader.readList(root.resolve(fileName));
        fileIterator = fileInformation.iterator();
    }

    public String getFileName(){
        return fileName;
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


    public loadType getUsingType(){
        return usingType;
    }
}
