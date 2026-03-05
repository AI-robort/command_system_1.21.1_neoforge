package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FileStructure;


import java.util.List;
import java.util.Map;
import java.util.Set;

public record TechTree(
        Map<String, techDetail> techNameAndDetail // key = techName
) {

    /**
     * 单个科技节点详细信息
     */
    public record techDetail(

            // 解锁该科技所需前置科技
            List<String> requestTech,

            // 科技树相对路径（例如 t0 -> t1 -> t2）
            String RelativePath,

            // 是否刷新概率（划时代科技）
            boolean RefreshProbability
    ) {

        /**
         * 空节点
         */
        public static techDetail empty() {
            return new techDetail(
                    List.of(),
                    "",
                    false
            );
        }

        /**
         * 创建节点
         */
        public static techDetail of(
                List<String> requestTech,
                String RelativePath,
                boolean RefreshProbability
        ) {
            return new techDetail(
                    requestTech == null ? List.of() : List.copyOf(requestTech),
                    RelativePath == null ? "" : RelativePath,
                    RefreshProbability
            );
        }

        /**
         * 是否为空节点
         */
        public boolean isEmpty() {
            return (requestTech == null || requestTech.isEmpty())
                    && (RelativePath == null || RelativePath.isEmpty())
                    && !RefreshProbability;
        }

        /**
         * 是否为划时代科技
         */
        public boolean isEpochMakingTechnology() {
            return RefreshProbability;
        }

        /**
         * 是否有前置科技
         */
        public boolean hasRequestTech() {
            return requestTech != null && !requestTech.isEmpty();
        }

    }


    /**
     * 空科技树
     */
    public static TechTree empty() {
        return new TechTree(
                Map.of(
                        "base",
                        techDetail.empty()
                )
        );
    }


    /**
     * 创建科技树
     */
    public static TechTree of(Map<String, techDetail> treeSet) {

        if (treeSet == null || treeSet.isEmpty()) {
            return empty();
        }

        return new TechTree(
                Map.copyOf(treeSet)
        );
    }


    /**
     * 是否为空树
     */
    public boolean isEmpty() {
        return techNameAndDetail == null || techNameAndDetail.isEmpty();
    }


    /**
     * 获取科技 detail
     */
    public techDetail getTech(String techName) {

        if (techName == null) {
            return techDetail.empty();
        }

        return techNameAndDetail.getOrDefault(
                techName,
                techDetail.empty()
        );
    }


    /**
     * 是否存在该科技
     */
    public boolean containsTech(String techName) {

        return techName != null
                && techNameAndDetail != null
                && techNameAndDetail.containsKey(techName);

    }


    /**
     * 获取所有科技名称
     */
    public Set<String> getAllTechName() {

        if (techNameAndDetail == null) {
            return Set.of();
        }

        return techNameAndDetail.keySet();

    }


    /**
     * 获取某科技的前置科技
     */
    public List<String> getRequestTech(String techName) {

        return getTech(techName).requestTech();

    }


    /**
     * 是否是划时代科技
     */
    public boolean isEpochMakingTechnology(String techName) {

        return getTech(techName).isEpochMakingTechnology();

    }


    /**
     * 是否可以解锁某科技（根据已拥有科技）
     */
    public boolean canUnlock(String techName, Set<String> ownedTech) {

        techDetail detail = getTech(techName);

        if (detail.isEmpty()) {
            return false;
        }

        if (!detail.hasRequestTech()) {
            return true;
        }

        if (ownedTech == null || ownedTech.isEmpty()) {
            return false;
        }

        for (String request : detail.requestTech()) {

            if (!ownedTech.contains(request)) {
                return false;
            }

        }

        return true;

    }


}
