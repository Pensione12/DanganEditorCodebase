package org.example.Trial.Loader;

import com.google.gson.*;
import org.example.Trial.NonStopDebate;
import org.example.Trial.SlashRebuttal;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;

/**
 * Loads whole trial from JSON file using gson lib
 */
public class TrialLoader {
    private static final Logger LOG = LoggerFactory.getLogger(TrialLoader.class);
    /**
     * Loading for trial
     *
     * @param path path to the trial JSON file
     * @return parsed trial data
     */
    public static TrialData load(String path) {
        try (Reader reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.error("ERROR: Couldn't not load trial {}", path);
                return null;
            }
            LOG.info("INFO: Loading trial...{}", path);
            Gson gson = new Gson();
            return gson.fromJson(reader, TrialData.class);
        } catch (Exception e) {
            LOG.error("ERROR: Couldn't not load trial {}: {}", path, e.toString());
            return null;
        }
    }

    public static NonStopDebate loadDebate(String path) {
        try (Reader reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.error("ERROR: Couldn't not load nonstopdebate {}", path);
                return null;
            }
            LOG.info("INFO: Loading debate...{}", path);
            Gson gson = new Gson();
            return gson.fromJson(reader, NonStopDebate.class);
        } catch (Exception e) {
            LOG.error("ERROR: Couldn't not load nonstopdebate {}: {}", path, e.toString());
            return null;
        }
    }

    public static SlashRebuttal loadRebuttal(String path) {
        try (Reader reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.warn("Missing rebuttal {}", path);
                return null;
            }
            SlashRebuttal round = new Gson().fromJson(reader, SlashRebuttal.class);
            if (round != null && round.validate()) return round;
            LOG.warn("Invalid rebuttal {}", path);
        } catch (Exception exception) {
            LOG.warn("Cannot load rebuttal {}", path, exception);
        }
        return null;
    }

    public static ChoiceData loadChoice(String path) {
        try (Reader reader = ResourceLoader.openReader(path)) {
            if (reader == null) {
                LOG.error("ERROR: Couldn't not load choices {}", path);
                return null;
            }
            LOG.info("INFO: Loading choice...{}", path);
            return new Gson().fromJson(reader, ChoiceData.class);
        } catch (Exception e) {
            LOG.error("ERROR: Couldn't not load choices {}: {}", path, e.toString());
            return null;
        }
    }
}
