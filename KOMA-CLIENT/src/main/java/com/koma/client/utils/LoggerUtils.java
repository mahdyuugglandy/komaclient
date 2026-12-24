package com.koma.client.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LoggerUtils {

    private static final Logger LOGGER = LogManager.getLogger("KOMA");

    private LoggerUtils() {
    }

    public static void info(String message) {
        LOGGER.info("[KOMA] " + message);
    }

    public static void warn(String message) {
        LOGGER.warn("[KOMA] " + message);
    }

    public static void error(String message) {
        LOGGER.error("[KOMA] " + message);
    }

    public static void error(String message, Throwable throwable) {
        LOGGER.error("[KOMA] " + message, throwable);
    }
}
