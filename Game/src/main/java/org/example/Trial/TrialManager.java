package org.example.Trial;
import org.example.Trial.Loader.*;
/**
 * Controls going into trial sequence
 */
public class TrialManager {

    private TrialData activeTrial;
    private int currentStepIndex = 0;
    private boolean active = false;

    public void startTrial(TrialData trial) {
    }

    public void endTrial() {
    }

    /**
     * Goes though next {@link TrialStep}
     */
    public void nextStep() {
    }

    /**
     * @return current trial step, or null if no trial is active
     */
    public TrialStep getCurrentStep() {
    }


    public boolean isActive() {
        return active;
    }

    public TrialData getActiveTrial() {
        return activeTrial;
    }

    public int getCurrentStepIndex() {
        return currentStepIndex;
    }
}