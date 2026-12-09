package org.blackhuhu.commandsystem.util.infrastructure;

import java.lang.ref.Cleaner;
import java.lang.ref.Reference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * MarkPool —— 全局编号池（同一类加载器内共享的可复用发号器）。
 *
 * <p>定位：与"时间语义"的 {@link ProducerStamp} 各管一个维度——
 * <b>本类是身份语义</b>（"是哪个"）：池化管理、释放复用。
 * 凡需要唯一键的使用点一律走本池，不再用 uuid 字符串
 * （int 比字符串便宜：比较、hash、存储全降维）。
 *
 * <p>号的语义是<b>槽位下标</b>：取号一次，之后用数组直取（零 hash、零装箱）。
 * 同一类加载器内所有调用方共享编号空间，尚未归还的编号不重复。
 * 不保证跨类加载器、跨进程或跨生命周期唯一，不能作为永久 UUID 使用。
 *
 * <p>使用 {@link #next(Object)}，将编号绑定到源头对象；源头被 GC 后，
 * 由 {@link Cleaner} 自动归还，无需调用方释放。池不强引用源头对象。
 * 自动归还依赖 GC 和清理线程，不保证即时执行；其他地方保存的整数不会保活源头，
 * 也不会在编号复用时自动失效，调用方不得将旧编号继续视为原对象的身份。
 *
 * <p>所有状态均为静态，由同一类锁保护；禁止创建独立编号池。
 * 不提供手动归还入口，避免源头仍存活时提前复用编号。
 */
public final class MarkPool {

    private static final Cleaner CLEANER = Cleaner.create();

    /** 单向递增计数器（只在发放时递增，尾部全空闲不回退）。 */
    private static int value = 0;

    /**
     * 空闲号集合：天然去重 + 有序；{@code pollFirst} 弹最小 =
     * "不可重复的小顶堆"，等价但更省。
     */
    private static final TreeSet<Integer> free = new TreeSet<>();

    private static final Map<Integer, Recycle> automatic = new HashMap<>();

    private MarkPool() {}

    /** 已发放过的号总数（含已释放的——即"水位"，归还时不回退）。 */
    public static synchronized int issued() { return value; }

    /** 当前已完成归还的空闲号数量，不触发或等待 GC。 */
    public static synchronized int freeCount() {
        return free.size();
    }

    /**
     * 为源头取号：优先复用最小空闲号；源头被 GC 后自动归还。
     *
     * <p>每次调用均分配一个编号，同一源头重复调用不会返回同一个编号。
     * 源头必须是实际拥有该编号的对象，不能传入临时对象或仅负责发号的管理器。
     * 若注册表等仍强引用源头，编号不会自动归还。
     *
     * @param source 非空的编号拥有者，其可达性决定编号的自动归还时机
     * @return 全局尚未归还的非负编号
     * @throws NullPointerException 源头为空
     * @throws IllegalStateException 编号已耗尽且没有空闲号
     */
    public static synchronized int next(Object source) {
        Objects.requireNonNull(source, "source");
        int mark = allocate();
        Recycle recycle = new Recycle(mark);
        try {
            automatic.put(mark, recycle);
            CLEANER.register(source, recycle);
            return mark;
        } catch (RuntimeException | Error failure) {
            automatic.remove(mark, recycle);
            free.add(mark);
            throw failure;
        } finally {
            Reference.reachabilityFence(source);
        }
    }

    private static int allocate() {
        Integer mark = free.pollFirst();
        if (mark != null) return mark;
        if (value == Integer.MAX_VALUE) {
            throw new IllegalStateException("编号池已耗尽");
        }
        return value++;
    }

    private static synchronized void recycle(Recycle recycle) {
        if (automatic.remove(recycle.mark, recycle)) {
            free.add(recycle.mark);
        }
    }

    private record Recycle(int mark) implements Runnable {

        @Override
        public void run() {
            recycle(this);
        }
    }
}
