package org.example.Trial.Loader;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the full structure of one class trial
 * A trial is bassicly divided into {@link org.example.Trial.Loader.TrialStep} which can either be dialogue
 * or NonStopdebate
 */
public class TrialData {

    private String music;

    public String getMusic() {
        return music;
    }

    private final List<TrialStep> steps = new ArrayList<>();
    public List<TrialStep> getSteps() {
        return steps;
    }
}