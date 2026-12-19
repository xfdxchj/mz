package com.craftminefixes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DebugLog {
    private static final Logger LOGGER = LoggerFactory.getLogger("craftminefixes-debug");

    private DebugLog() {
    }

    public static void log(String message) {
        LOGGER.info("[craftminefixes-debug] [{}] {}", Thread.currentThread().getName(), message);
    }

    public static void logStack(String message) {
        StackTraceElement[] trace = new Throwable().getStackTrace();
        StringBuilder sb = new StringBuilder();
        sb.append("[craftminefixes-debug] [").append(Thread.currentThread().getName()).append("] ").append(message);
        for (int i = 1; i < Math.min(trace.length, 14); i++) {
            sb.append(" |").append(trace[i]);
        }
        LOGGER.info(sb.toString());
    }
}
