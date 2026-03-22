package org.blackhuhu.commandsystem.Util.CheckUtil;

import org.blackhuhu.commandsystem.API.GuiFunction.Node;

import java.util.List;

public class NodeTreeChecker {

    // 普通模式：只打印 type
    public static void print(Node root) {
        print(root, false);
    }

    // 深层模式：打印 type + props
    public static void printWithProps(Node root) {
        print(root, true);
    }

    // 核心方法
    private static void print(Node node, boolean deep) {
        print(node, deep, 0);
    }

    // 带层级的递归打印
    private static void print(Node node, boolean deep, int level) {
        if (node == null) return;

        // 缩进（表示层级）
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
                print(child, deep, level + 1);
            }
        }
    }
}