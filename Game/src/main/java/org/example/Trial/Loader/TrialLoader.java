package org.example.Trial.Loader;

import com.google.gson.Gson;
import java.io.FileReader;

/**
 * Loads whole trial from JSON file using gson lib
 */
public class TrialLoader {

    /**
     * Loading for trial
     *
     * @param path path to the trial JSON file
     * @return parsed trial data
     */
    public static TrialData load(String path) {
        try (FileReader reader = new FileReader(path)) {
            Gson gson = new Gson();
            return gson.fromJson(reader, TrialData.class);
        } catch (Exception e) {
            System.out.println("Exception intr" + e);
            return null;
        }
    }
}