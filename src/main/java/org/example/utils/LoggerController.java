package org.example.utils;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

/**
 * Allows control of application logging.
 */
public class LoggerController {

    private static boolean enabled = true;

    /**
     * Toggles logging between enabled and off states.
     */
    public static void toggle() {
        if (enabled) {
            setLevel(Level.OFF);
            enabled = false;
        } else {
            enabled = true;
        }
    }

    /**
     * Sets the root Logback logging level.
     *
     * @param level new logging level to apply globally
     */
    public static void setLevel(Level level) {
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(level);
    }
}