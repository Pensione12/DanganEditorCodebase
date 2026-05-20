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
            setLevel("OFF");
            enabled = false;
        } else {
            setLevel("INFO");
            enabled = true;
        }
    }

    /**
     * Sets the root Logback logging level.
     *
     * @param level new logging level name to apply globally
     */
    public static void setLevel(String level) {
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.valueOf(level));
    }
}
