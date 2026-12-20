package com.nexora.jobportal.util;

import java.util.logging.Logger;
import java.util.logging.Level;

public final class AnalyticsLogger {

    private static final Logger LOGGER =
            Logger.getLogger("JobPortalApplicationTracker");

    private AnalyticsLogger() {
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warning(String message) {
        LOGGER.warning(message);
    }

    public static void error(String message, Exception exception) {
        LOGGER.log(Level.SEVERE, message, exception);
    }

    public static void logActivity(String activity) {
        LOGGER.info("USER ACTIVITY: " + activity);
    }
}
