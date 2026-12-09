package org.blackhuhu.commandsystem.api.util.version;

import java.util.Optional;

/**
 * 一张注册表在一个逻辑端的版本控制入口。每个注册处理器实现或委托此接口，
 * 直接读写目标表内的声明，不维护候选列表或独立的版本表。
 * 调用方先检查端、签名和权限契约。查版本和登记都不得构造业务实例或执行工厂。
 *
 * @param <K> 当前表内的完整公开键，跨模组覆盖时沿用原键
 * @param <T> 当前表的声明类型
 */
public interface VersionControl<K, T> {
    /**
     * 一条尚未执行的注册声明。实现版本独立于 API 引入版本、数据类型版本及网络格式。
     *
     * @param implementationVersion 用于比较的实现版本，未显式指定时由处理器填入所属模组版本
     * @param provider 提供此实现的模组 ID
     * @param member 声明类名，方法级声明还包括方法名及签名
     * @param declaration 交给注册处理器的描述信息，可包含延迟工厂
     * @param <T> 该注册表的声明类型
     */
    record Entry<T>(String implementationVersion, String provider, String member, T declaration) {}

    /** 单次登记的结果。只有新增和替换会改动目标表。 */
    enum Result {
        INSERTED, REPLACED, SKIPPED_LOWER, SKIPPED_EQUAL
    }

    /**
     * 查询当前声明的实现版本。键未登记时返回空，查询结果不作为后续写入的依据。
     * @param key 当前表内的公开键
     * @return 查询时该键对应的实现版本
     */
    Optional<String> currentVersion(K key);

    /**
     * 按当前 FML 使用的 Maven 版本规则比较。负数表示左侧低，零表示等价，正数表示左侧高。
     * 例如 1.10 高于 1.9，1.0 与 1.0.0 等价。
     * @throws IllegalArgumentException 缺少版本或版本为空白
     */
    int compare(String left, String right);

    /**
     * 在注册阶段按键完成一次不可分割的查表、比较和写入。无旧项时新增，新版本更高时
     * 整条替换，更低时跳过。版本等价时保留原项，记录一条 ERROR 日志并返回跳过结果，
     * 不抛出冲突异常，不中断后续注册。日志包含表路径、逻辑端、键和双方版本、模组及成员。
     * 只与表中当前项比较，不追溯已跳过或被替换的声明。
     *
     * @param key 当前表内的公开键
     * @param incoming 已通过兼容性检查的声明
     * @return 本次登记的结果
     * @throws IllegalArgumentException 键、来源、成员、版本或声明缺失
     */
    Result register(K key, Entry<T> incoming);
}
