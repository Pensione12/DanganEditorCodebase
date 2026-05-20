package org.example.Dialogue;

import com.google.gson.Gson;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;

/**
 * Loads dialogue scenes from JSON files using Gson lib
 */
public class DialogueLoader {
    private static final Logger LOG = LoggerFactory.getLogger(DialogueLoader.class);
    /**
     * Loads dialogues from json to DialogueScene
     * @param path path to json
     * @return Loaded DialogueScene ready to begin
     */
    public static DialogueScene load(String path) {
        try (Reader reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.error("ERROR: Could not load dialogue {}", path);
                return null;
            }
            Gson gson = new Gson();
            LOG.info("INFO: Loading dialogue...{}", path);
            return gson.fromJson(reader, DialogueScene.class);
        } catch (Exception e) {
            LOG.error("ERROR: Could not load dialogue {}: {}", path, e.toString());
            return null;
        }
    }
}
