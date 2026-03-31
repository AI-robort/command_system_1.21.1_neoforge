package org.blackhuhu.commandsystem.Util.CheckUtil;

import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;

import java.util.List;

public class NodeTreeChecker {

    // ---------- 简单调用接口 ----------

    // 普通打印（只打印 type）
    public static void print(Node root) {
        print(root, false, null);
    }

    // 深层打印（打印 type + props）
    public static void printWithProps(Node root) {
        print(root, true, null);
    }

    // 打印与指定文件关联的节点（只打印 type）
    public static void print(NodeFile file, Node root) {
        print(root, false, file);
    }

    // 打印与指定文件关联的节点（打印 type + props）
    public static void printWithProps(NodeFile file, Node root) {
        print(root, true, file);
    }

    // ---------- 核心递归方法 ----------
    private static void print(Node node, boolean deep, NodeFile file) {
        print(node, deep, file, 0);
    }

    private static void print(Node node, boolean deep, NodeFile file, int level) {
        if (node == null) return;

        // 如果指定了文件，且节点不属于该文件，就跳过
        if (file != null && node != file && file != node.getAssociationFile()) {
            return;
        }

        // 缩进表示层级
        String indent = "  ".repeat(level);

        // 基础信息
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("|- ").append(node.getType());

        // 深层模式打印 props
        if (deep && node.getProps() != null && !node.getProps().isEmpty()) {
            sb.append(" | props=").append(node.getProps());
        }

        System.out.println(sb);

        // 递归子节点
        List<? extends Node> children = node.getChildren();
        if (children != null) {
            for (Node child : children) {
                print(child, deep, file, level + 1);
            }
        }
    }
}