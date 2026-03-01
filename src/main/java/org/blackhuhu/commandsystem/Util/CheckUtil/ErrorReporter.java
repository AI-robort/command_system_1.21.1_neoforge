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

    public static boolean FORCE_CRASH = true;

    private ErrorReporter() {}

    public static void log(@Nullable String context, Throwable t,boolean isClient) {
        log(context, t, false, null,isClient);
    }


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

                forceCrash(t);
            } else {

                if (playerOrNull instanceof ServerPlayer player) {
                    kickPlayer(player, t);
                }
            }
        }
    }


    private static void forceCrash(Throwable t) {
        CrashReport report = CrashReport.forThrowable(t, "Mod forced crash");
        throw new ReportedException(report);
    }


    private static void kickPlayer(ServerPlayer player, Throwable t) {
        player.connection.disconnect(
                Component.literal("Mod detected critical error, you were disconnected.\n" +
                        "Error: " + t.getClass().getSimpleName())
        );
    }
}
