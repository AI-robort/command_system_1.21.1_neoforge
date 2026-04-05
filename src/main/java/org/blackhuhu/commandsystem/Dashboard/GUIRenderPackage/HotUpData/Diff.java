package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import org.blackhuhu.commandsystem.API.GuiFunction.Component;
import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.BaseComponent;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.ComponentPackage.FileNodeComponent;
import org.blackhuhu.commandsystem.Util.MyMath;

import java.util.*;
import java.util.function.Function;

public class Diff {
    /*
    更新树算法，流程为判断cache里面的数据是否为目标修改方法，如果不是就重新计算更新缓存

    我的方法将会遍历三次节点，第一遍会遍历新树和旧树，将旧树不同于新树的地方的节点全部释放。
    第二遍会遍历新树的节点缓存，将每个type的节点的数量进行比对，多出来的节点关闭掉，少的节点新建补全，
    最后就是照着新树装载节点，最后进行props的初始化，让旧树彻底变成新树
     */

    private final FileNodeComponent rootComponent;

    public Diff(FileNodeComponent root){
        this.rootComponent = root;
    }

    public void upData(FileVNode newVNode) {
        Function<Node, Boolean> filter_conditions = k -> k.getAssociationFile() == this.rootComponent;
        //第一轮遍历，释放所有的不正确type的节点
        releaseNode(this.rootComponent, newVNode,filter_conditions);
        //第二轮遍历节点存储表，将不足的节点补全而将超出数量的节点清除
        nodeAlignment(newVNode,filter_conditions);
        //第三轮遍历开始将之前的null占位给补上节点表中的释放节点
        reloadNode(this.rootComponent,newVNode,filter_conditions);
    }

    /*
    释放节点函数，该函数的作用是找出所有符合条件的节点索引，然后从后往前释放节点
    要是旧节点数量多，就释放后remove该节点。旧节点数量少就不管。
     */

    private void releaseNode(Node oldParent, Node newParent,
                             Function<Node, Boolean> filter_conditions) {
        List<? extends Node> oldChildren = oldParent.getChildren();
        List<? extends Node> newChildren = newParent.getChildren();
        // 注意：这里要基于 oldParent，而不是 rootComponent
        List<Integer> indexList = oldParent.getChildren(filter_conditions);
        int max = Math.max(indexList.size(), newChildren.size());
        for (int i = max - 1; i >= 0; i--) {
            Integer oldIndex = i < indexList.size() ? indexList.get(i) : null;
            BaseComponent oldNode = (oldIndex != null && oldIndex < oldChildren.size())
                    ? (oldChildren.get(oldIndex) instanceof BaseComponent component ? component : null)
                    : null;
            Node newNode = i < newChildren.size() ? newChildren.get(i) : null;
            //旧有新没有：该节点得去除
            if (oldNode != null && newNode == null) {
                oldNode.release(filter_conditions);
                oldChildren.remove((int) oldIndex);
            }
            //旧的type不同，就释放节点
            else if (oldNode != null && !oldNode.getType().equals(newNode.getType())) {
                oldNode.release(filter_conditions);
            }
            // 继续递归
            else if (oldNode != null) {
                releaseNode(oldNode, newNode, filter_conditions);
            }
        }
    }

    private void nodeAlignment(FileVNode newVNode,
                               Function<Node, Boolean> filter_conditions){
        Builder.ComponentTree component_builder = new Builder.ComponentTree();
        Map<String, Set<Node>> old_node_pool = rootComponent.getTreeNodeList();
        Map<String, Set<Node>> new_node_pool = newVNode.getTreeNodeList();

        Set<String> intersection_keys = MyMath.intersection(old_node_pool.keySet(),new_node_pool.keySet());
        Set<String> difference_keys = MyMath.symmetricDifference(old_node_pool.keySet(),new_node_pool.keySet());

        // 情况1：新旧池子里都有的key
        for (String entry : intersection_keys) {
            Set<Node> old_nodes = old_node_pool.computeIfAbsent(entry,k -> new LinkedHashSet<>());
            Set<Node> new_nodes = new_node_pool.computeIfAbsent(entry,k -> new LinkedHashSet<>());
            int oldSize = old_nodes.size();
            int newSize = new_nodes.size();

            // 1. 旧少 -> 补节点
            if (oldSize < newSize) {
                int need = newSize - oldSize;
                for (int i = 0; i < need; i++) {
                    Node newNode = component_builder.createReleasedNode(entry,rootComponent.getRoot());
                    component_builder.onAssociation(newNode, rootComponent);
                }
            }
            // 2. 旧多 -> 释放多余节点
            else if (oldSize > newSize) {
                int needRemove = oldSize - newSize;
                Iterator<Node> iterator = old_nodes.iterator();
                while (needRemove > 0 && iterator.hasNext()) {
                    Node node = iterator.next();
                    if (node instanceof Component component && component.isReleasedNode()){
                        component.close();
                        iterator.remove();
                        needRemove--;
                    }
                }
            }
        }
        // 情况2：新旧池子只有一个有的节点，要么全盘清除，要么重新创建节点
        for (String key : difference_keys) {
            // 旧有，新没有 -> 全部释放
            if (old_node_pool.containsKey(key)) {
                Set<Node> old_nodes = old_node_pool.get(key);
                for (Node node : old_nodes) {
                    if (node instanceof Component component) component.close();
                }
                old_node_pool.remove(key);
            }

            // 新有，旧没有 -> 创建整组
            else if (new_node_pool.containsKey(key)) {
                Set<Node> new_nodes = new_node_pool.get(key);
                for (int i = 0; i < new_nodes.size(); i++) {
                    Node node = component_builder.createReleasedNode(key,rootComponent.getRoot());
                    component_builder.onAssociation(node, rootComponent);
                }
            }
        }
    }

    private void reloadNode(Component oldParent, Node newParent,
                            Function<Node, Boolean> filter_conditions) {
        List<? extends Node> oldChildren = oldParent.getSelfNode().getChildren();
        List<? extends Node> newChildren = newParent.getChildren();
        List<Integer> indexList = oldParent.getSelfNode().getChildren(filter_conditions);
        int max = Math.max(indexList.size(), newChildren.size());
        for (int i = 0; i < max; i++) {
            Integer oldIndex = i < indexList.size() ? indexList.get(i) : null;
            BaseComponent oldNode = (oldIndex != null && oldIndex < oldChildren.size())
                    ? (oldChildren.get(oldIndex) instanceof BaseComponent component ? component : null)
                    : null;
            Node newNode = i < newChildren.size() ? newChildren.get(i) : null;

            // 情况1：新旧都有且 type 相同 → 复用更新
            if (oldNode != null && newNode != null && oldNode.getType().equals(newNode.getType())) {
                oldNode.setProps(newNode.getProps());
                reloadNode(oldNode, newNode, filter_conditions);
            }
            // 其他情况（新增、替换）都走统一的挂载流程
            else if (newNode != null) {
                // 如果是替换场景，oldIndex 对应的旧节点会被覆盖掉（池化管理由 pickFromPool 负责）
                Component targetNode = (oldNode != null && oldNode.getType().equals(newNode.getType()))
                        ? oldNode : pickFromPool(newNode.getType());

                oldParent.loadNewNode(targetNode.getSelfNode(), oldIndex);
                targetNode.setProps(newNode.getProps());
                reloadNode(targetNode, newNode, filter_conditions);

            }
            // 情况3：旧有，新没有 → 异常（按你原有逻辑保留）
            else if (oldNode != null) {
                throw new RuntimeException("释放节点方法出错，有没移除的旧节点" + oldNode.getType());
            }
        }
    }

    private Component pickFromPool(String type) {
        Set<Node> pool = rootComponent.getTreeNodeList().get(type);
        if (pool == null || pool.isEmpty()) {
            throw new RuntimeException("节点池为空: " + type);
        }
        for (Node node : pool) {
            if (node instanceof Component component
                    && component.isReleasedNode()) {
                return component;
            }
        }
        throw new RuntimeException("释放函数出错，该错误导致节点池中没有被释放节点" + type);
    }
}
