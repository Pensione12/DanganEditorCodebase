package org.example.Trial.Loader;

import org.example.States.TrialState;
import org.example.Trial.ClosingArgument;

import java.util.List;

/**
 * A class trial step with a resource path or inline reconstruction panels.
 */
public class TrialStep {

    private String music;

    public String getMusic() {
        return music;
    }

    private String id;
    public String getId() { return id; }
    private TrialState type;
    private String path;
    private List<ClosingArgument.Panel> panels;

    public List<ClosingArgument.Panel> getPanels() {
        return panels;
    }

    public TrialState getType() {
        return type;
    }

    public String getPath() {
        return path;
    }
}
