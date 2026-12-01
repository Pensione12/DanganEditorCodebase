package org.example.Trial.Loader;

import org.example.Trial.Evidence;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the full structure of one class trial
 * A trial is bassicly divided into {@link org.example.Trial.Loader.TrialStep} which can either be dialogue
 * or NonStopdebate
 */
public class TrialData {

    public static final int DEFAULT_MAX_HEALTH = 8;
    public static final int DEFAULT_TIME_LIMIT_SECONDS = 300;

    private String music;
    private List<Evidence> startingEvidence = List.of();
    private int maxHealth = DEFAULT_MAX_HEALTH;
    private int timeLimitSeconds = DEFAULT_TIME_LIMIT_SECONDS;

    public List<Evidence> getStartingEvidence() {
        return startingEvidence == null ? List.of() : startingEvidence;
    }

    public int getMaxHealth() {
        return maxHealth > 0 ? maxHealth : DEFAULT_MAX_HEALTH;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds > 0 ? timeLimitSeconds : DEFAULT_TIME_LIMIT_SECONDS;
    }

    public String getMusic() {
        return music;
    }

    private final List<TrialStep> steps = new ArrayList<>();
    public List<TrialStep> getSteps() {
        return steps;
    }
}