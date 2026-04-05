package org.blackhuhu.commandsystem.Util.CheckUtil;

import org.blackhuhu.commandsystem.API.GuiFunction.Node;
import org.blackhuhu.commandsystem.API.GuiFunction.NodeFile;

import java.util.List;
import java.util.function.Function;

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

    // 过滤打印（只打印符合条件的节点）
    public static void print(Node root, Function<Node, Boolean> filter_conditions) {
        print(root, false, filter_conditions);
    }

    // 过滤打印（带 props）
    public static void printWithProps(Node root, Function<Node, Boolean> filter_conditions) {
        print(root, true, filter_conditions);
    }

    // ---------- 核心入口 ----------
    private static void print(Node node, boolean deep, Function<Node, Boolean> filter_conditions) {
        print(node, deep, filter_conditions, 0);
    }

    // ---------- 核心递归 ----------
    private static void print(Node node, boolean deep,
                              Function<Node, Boolean> filter_conditions,
                              int level) {
        if (node == null) return;

        // 本节点无论如何都打印（忽略 filter_conditions）
        String indent = "  ".repeat(level);
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("|- ").append(node.getType());

        if (deep && node.getProps() != null && !node.getProps().isEmpty()) {
            sb.append(" | props=").append(node.getProps());
        }
        System.out.println(sb);

        // 递归子节点：仅当子节点满足条件时才递归
        List<? extends Node> children = node.getChildren();
        if (children != null) {
            for (Node child : children) {
                boolean childMatch = (filter_conditions == null) || Boolean.TRUE.equals(filter_conditions.apply(child));
                if (childMatch) {
                    print(child, deep, filter_conditions, level + 1);
                }
            }
        }
    }
}