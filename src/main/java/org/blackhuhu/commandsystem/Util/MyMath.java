package org.blackhuhu.commandsystem.Util;

import org.joml.Vector2d;
import org.joml.Vector3d;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MyMath {

    private static final double SENSITIVITY = 1.0;    // 全域灵敏度缩放
    private static final double DISTANCE_THRESHOLD = 10.0;
    public static double Normalization(double part,double total ){
        return (part - total * 0.5) / (total * 0.5);
    }

    public static double clamp(double v, double a, double b) {
        return Math.max(a, Math.min(b, v));
    }

    public static final double Compensation_ratio = 1.097;

    public static double processAxis(double v) {
        double abs = Math.abs(v);
        if (abs <= 0.95) return 0.0;
        double mapped = (abs - 0.95) / (1.0 - 0.95);
        return mapped * Math.signum(v);
    }

    public static double MouseSensitivity(double x){
        return x * SENSITIVITY;
    }
    // returns whether b is between a and c
    public static boolean isBetween(double a, double b, double c) {
        return (b - a) * (c - b) >= 0;
    }

    public static Vector2d getMiddle(Vector2d first, Vector2d next){
        return new Vector2d((first.x + next.x) / 2,(first.y + next.y) /2);
    }

    public static boolean InPlace(int position, int range, int nowPlace) {
        int max = position + range;
        return nowPlace >= position && nowPlace <= max;
    }


    /**
     * 检测两个Vector2d点的距离是否超过阈值，判断是否需要写入Box
     * @param click 点击点坐标
     * @param press 按压点坐标
     * @return 距离满足条件返回true（需要写入），否则false
     */
    public static boolean needWriteBox(Vector2d click, Vector2d press) {
        // 空值校验：避免空指针异常（必加，提升代码健壮性）
        if (click == null || press == null) {
            return false; // 或根据业务需求返回true，建议默认false
        }

        // 计算两个点在x、y轴的差值
        double dx = click.x - press.x;
        double dy = click.y - press.y;

        // 欧几里得距离公式：
        // 优化：直接比较距离的平方和阈值的平方，避免开方运算，提升性能
        double distanceSquared = dx * dx + dy * dy;
        double thresholdSquared = DISTANCE_THRESHOLD * DISTANCE_THRESHOLD;

        // 核心判断：若两点距离超过阈值，返回true（需要写入），反之false
        // 可根据业务需求修改为 小于等于阈值返回true（只需把>换成<=）
        return distanceSquared > thresholdSquared;
    }

    public static Vector3d addVector3d(Vector3d vec, Vector3d unitVec, float scale) {
        Vector3d unitVecLocal = new Vector3d(0,0,0);
        unitVecLocal.set(unitVec);
        unitVecLocal.mul(scale);
        Vector3d vecLocal = new Vector3d(0,0,0);
        vecLocal.set(vec);
        vecLocal.add(unitVecLocal);
        return vecLocal;
    }
    // 1. 并集 (Union)
    public static <T> Set<T> union(Collection<T> set1, Collection<T> set2) {
        return Stream.concat(set1.stream(), set2.stream())
                .collect(Collectors.toSet());
    }

    public static <T> List<T> unionToList(Collection<T> list1, Collection<T> list2) {
        return Stream.concat(list1.stream(), list2.stream())
                .distinct()
                .collect(Collectors.toList());
    }

    // 2. 交集 (Intersection)
    public static <T> Set<T> intersection(Collection<T> set1, Collection<T> set2) {
        return set1.stream()
                .filter(set2::contains)
                .collect(Collectors.toSet());
    }

    // 3. 差集 (Difference: set1 - set2)
    public static <T> Set<T> difference(Collection<T> set1, Collection<T> set2) {
        return set1.stream()
                .filter(e -> !set2.contains(e))
                .collect(Collectors.toSet());
    }

    // 4. 对称差集 (Symmetric Difference) - 只在一个集合中的元素
    public static <T> Set<T> symmetricDifference(Collection<T> set1, Collection<T> set2) {
        Set<T> union = union(set1, set2);
        Set<T> intersection = intersection(set1, set2);
        return difference(union, intersection);
    }

    // 5. 判断子集 (Subset)
    public static <T> boolean isSubset(Collection<T> subset, Collection<T> superset) {
        return superset.containsAll(subset);
    }

    // 6. 笛卡尔积 (Cartesian Product)
    public static <T, U> Set<List<Object>> cartesianProduct(Collection<T> set1, Collection<U> set2) {
        return set1.stream()
                .flatMap(a -> set2.stream()
                        .map(b -> Arrays.asList(a, b)))
                .collect(Collectors.toSet());
    }

    // 7. 去重并集（保持顺序）
    public static <T> List<T> unionOrdered(Collection<T> list1, Collection<T> list2) {
        Set<T> seen = new LinkedHashSet<>(list1);
        seen.addAll(list2);
        return new ArrayList<>(seen);
    }

}

