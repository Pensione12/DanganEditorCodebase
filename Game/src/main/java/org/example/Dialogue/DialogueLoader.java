package org.example.Dialogue;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;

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

        try (FileReader reader = new FileReader(path)) {
            Gson gson = new Gson();
            LOG.info("INFO: Loading dialogue...{}", path);
            return gson.fromJson(reader, DialogueScene.class);
        } catch (Exception e) {
            LOG.error("ERROR: Could not load dialogue {}", path);
            return null;
        }
    }
}