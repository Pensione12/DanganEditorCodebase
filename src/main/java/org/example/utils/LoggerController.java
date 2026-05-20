package org.example.utils;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

public class LoggerController {

    private static boolean enabled = true;

    public static void toggle() {
        if (enabled) {
            setLevel(Level.OFF);
            enabled = false;
        } else {
            enabled = true;
        }
    }

    public static void setLevel(Level level) {
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(level);
    }
}