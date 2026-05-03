package org.example.Trial.Loader;

import org.example.Trial.Loader.TrialState;
import org.example.Trial.TrialManager;

/**
 * Represents one step in a class trial
 * For now can be either Dialogue or NonStopDebate
 * Has path to coresponding JSON file
 */
public class TrialStep extends TrialData {

    private TrialState type;
    private String path;

    public TrialState getType() {
        return type;
    }

    public String getPath() {
        return path;
    }
}