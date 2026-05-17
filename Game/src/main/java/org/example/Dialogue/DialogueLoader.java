package org.example.Dialogue;

import com.google.gson.Gson;

import java.io.FileReader;

/**
 * Loads dialogue scenes from JSON files using Gson lib
 */
public class DialogueLoader {

    /**
     * Loads dialogues from json to DialogueScene
     * @param path path to json
     * @return Loaded DialogueScene ready to begin
     */
    public static DialogueScene load(String path) {

        try (FileReader reader = new FileReader(path)) {
            Gson gson = new Gson();
            System.out.println("Loaded dialogue" + path);
            return gson.fromJson(reader, DialogueScene.class);
        } catch (Exception e) {
            System.out.println(e);
            System.out.println("ERROR: Could not load dialogue" + path);
            return null;
        }
    }
}