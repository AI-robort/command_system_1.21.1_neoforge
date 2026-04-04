package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import org.blackhuhu.commandsystem.API.GuiFunction.FileNodeInit;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Util.CheckUtil.NodeTreeChecker;

import java.util.ArrayList;
import java.util.List;

public class Diff {
    /*
    更新树算法，流程为判断cache里面的数据是否为目标修改方法，如果不是就重新计算更新缓存

    我的方法将会遍历三次节点，第一遍会遍历新树和旧树，将旧树不同于新树的地方的节点全部释放。
    第二遍会遍历新树的节点缓存，将每个type的节点的数量进行比对，多出来的节点关闭掉，少的节点新建补全，
    最后就是照着新树装载节点，最后进行props的初始化，让旧树彻底变成新树
     */
    private static FileVNode node = null;





    public static void upData(FileNodeComponent componentTree, FileVNode newVNode) {
        //NodeTreeChecker.print(componentTree,componentTree);
        System.out.println("========================");
        NodeTreeChecker.print(newVNode,newVNode);
        System.out.println("------------------------");
        NodeTreeChecker.print(componentTree,componentTree);
        System.out.println("========================");
        //第一轮遍历，释放所有的不正确type的节点
//        releaseNode(componentTree,componentTree,newVNode);
//        //第二轮遍历节点存储表，将不足的节点补全而将超出数量的节点清除
//        nodeAlignment(componentTree,newVNode);
        //第三轮遍历开始将之前的null占位给补上节点表中的释放节点

    }

    private static void releaseNode(FileNodeComponent associationFileNode,Node oldNode,Node newVNode) {
        if (oldNode == null || newVNode == null || associationFileNode == null) return;
        if (associationFileNode != oldNode  && oldNode.getAssociationFile() != associationFileNode) return;
        //这里要改改，让它能够过滤掉所有非根节点节点
        List<? extends Node> oldChildren = oldNode.getChildren();
        List<? extends Node> newChildren = newVNode.getChildren();
        List<Integer> oldIdx = collectValidIndex(oldChildren, associationFileNode);
        int maxSize = Math.max(oldIdx.size(), newChildren.size());

        List<Integer> removeList = new ArrayList<>();

        for (int i = 0;i < maxSize; i++){
            Integer oi = i < oldIdx.size() ? oldIdx.get(i) : null;
            Integer ni = i < newChildren.size() ? i : null;

            if (oi != null && ni != null) {
                Node oldChild = oldChildren.get(oi);
                Node newChild = newChildren.get(ni);

                if (oldChild == null || newChild == null) continue;

                if (!oldChild.getType().equals(newChild.getType())) {
                    //oldChild.release(associationFileNode);
                    oldChildren.set(oi, null);
                } else {
                    releaseNode(associationFileNode, oldChild, newChild);
                }

            } else if (oi != null) {
                // 旧多
                Node oldChild = oldChildren.get(oi);
                if (oldChild != null) {
                    removeList.add(oi);
                }
            } else {
                // 新多
                // 不需要补位，因为真实 children 已经有结构
                // 如果你一定要补，可以在原位置插，但一般不建议
                oldChildren.add(null); // 补位
            }
        }

    }


    private static List<Integer> collectValidIndex(List<? extends Node> children, FileNodeComponent file) {
        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < children.size(); i++) {
            Node node = children.get(i);
            if (node == null) continue;
            if (node == file || node.getAssociationFile() == file) {
                indexes.add(i);
            }
        }
        return indexes;
    }
    private static void nodeAlignment(FileNodeComponent componentTree, FileVNode newVNode){
        FileNodeInit<FileNodeComponent> componentBuilder = new Builder.ComponentTree();




    }

}
