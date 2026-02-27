package org.blackhuhu.commandsystem.Util.CheckUtil;

import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.blackhuhu.commandsystem.CommandSystem;
import org.jetbrains.annotations.Nullable;

public final class ErrorReporter {

    private static final Logger LOGGER = LogManager.getLogger(CommandSystem.MODID);

    /** 默认是否强制崩溃客户端 / 服务端触发逻辑 */
    public static boolean FORCE_CRASH = true;

    private ErrorReporter() {}

    /** 普通调用，客户端传 null */
    public static void log(@Nullable String context, Throwable t,boolean isClient) {
        log(context, t, false, null,isClient);
    }

    /**
     * @param context 错误上下文
     * @param t 异常
     * @param force 是否强制执行崩溃/踢玩家逻辑
     * @param playerOrNull 服务端触发异常的玩家，可为 null
     */
    public static void log(@Nullable String context, Throwable t, boolean force, @Nullable Object playerOrNull,boolean isClient) {

        // 日志时间
        String time = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 找到异常来源
        StackTraceElement origin = null;
        for (StackTraceElement ste : t.getStackTrace()) {
            if (!ste.getClassName().contains("ErrorReporter")) {
                origin = ste;
                break;
            }
        }

        String where = origin == null
                ? "Unknown"
                : origin.getClassName() + "." + origin.getMethodName()
                + "(" + origin.getFileName() + ":" + origin.getLineNumber() + ")";

        LOGGER.error(
                "\n================= ERROR =================\n" +
                        "Time   : {}\n" +
                        "Type   : {}\n" +
                        "Where  : {}\n" +
                        (context != null ? "Context: {}\n" : "") +
                        "Throwable : {}\n" +
                        "=========================================",
                time,
                t.getClass().getName(),
                where,
                context,
                t
        );

        if (FORCE_CRASH || force) {
            if (isClient) {
                // 客户端崩溃
                forceCrash(t);
            } else {
                // 服务端仅踢触发异常的玩家
                if (playerOrNull instanceof ServerPlayer player) {
                    kickPlayer(player, t);
                }
            }
        }
    }

    /** 客户端崩溃 */
    private static void forceCrash(Throwable t) {
        CrashReport report = CrashReport.forThrowable(t, "Mod forced crash");
        throw new ReportedException(report);
    }

    /** 踢出指定玩家 */
    private static void kickPlayer(ServerPlayer player, Throwable t) {
        player.connection.disconnect(
                Component.literal("Mod detected critical error, you were disconnected.\n" +
                        "Error: " + t.getClass().getSimpleName())
        );
    }
}
