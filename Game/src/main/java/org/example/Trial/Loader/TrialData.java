package org.example.Trial.Loader;

import java.util.ArrayList;
import java.util.List;

import org.example.Trial.TrialManager;
import org.example.Trial.TrialStep;

/**
 * Represents the full structure of one class trial
 * A trial is bassicly divided into {@link org.example.Trial.TrialStep} which can either be dialogue
 * or NonStopdebate
 */
public class TrialData extends TrialManager {

    private String id;
    private List<TrialStep> steps = new ArrayList<>();

    public String getId() {
        return id;
    }

    public List<TrialStep> getSteps() {
        return steps;
    }
}