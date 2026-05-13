package org.example.Trial.Loader;

import com.google.gson.*;
import org.example.Trial.NonStopDebate;

import java.io.FileReader;
import java.io.Reader;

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
        try (Reader reader = new FileReader(path)) {
            Gson gson = new Gson();
            return gson.fromJson(reader, TrialData.class);
        } catch (Exception e) {
            System.out.println("ERROR: Could not load trial " + path);
            return null;
        }
    }

    public static NonStopDebate loadDebate(String path) {
        try (Reader reader = new FileReader(path)) {
            Gson gson = new Gson();
            return gson.fromJson(reader, NonStopDebate.class);
        } catch (Exception e) {
            System.out.println("ERROR: Could not load nonstop debate " + path);
            return null;
        }
    }
}