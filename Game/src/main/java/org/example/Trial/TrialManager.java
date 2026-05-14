package org.example.Trial;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueManager;
import org.example.Dialogue.DialogueScene;
import org.example.States.TrialState;
import org.example.Trial.Loader.TrialData;
import org.example.Trial.Loader.TrialLoader;
import org.example.Trial.Loader.TrialStep;

import java.util.ArrayList;
import java.util.List;

/**
 * Controls class trial flow.
 * DialogueManager stays separate: TrialManager only asks it to start dialogue steps.
 */
public class TrialManager {

    private TrialData activeTrial;
    private NonStopDebate activeDebate;
    private int currentStepIndex = 0;
    private boolean active = false;
    private String message = "";

    private final List<TruthBullet> truthBullets = new ArrayList<>();
    private int selectedBulletIndex = 0;

    public void initTrial(String trialPath, DialogueManager dialogueManager, EvidenceManager investigationEvidence) {
        TrialData trial = TrialLoader.load(trialPath);
        createTruthBulletsFromEvidence(investigationEvidence);
        startTrial(trial, dialogueManager, investigationEvidence);
    }

    public void startTrial(TrialData trial, DialogueManager dialogueManager, EvidenceManager investigationEvidence) {
        if (trial == null || trial.getSteps() == null || trial.getSteps().isEmpty()) {
            System.out.println("Cannot start empty trial.");
            return;
        }

        this.activeTrial = trial;
        this.currentStepIndex = 0;
        this.active = true;
        this.activeDebate = null;
        this.message = "Class trial started.";

        beginCurrentStep(dialogueManager);
    }

    private void createTruthBulletsFromEvidence(EvidenceManager investigationEvidence) {
        truthBullets.clear();
        selectedBulletIndex = 0;

        if (investigationEvidence == null) {
            return;
        }



        for (Evidence evidence : investigationEvidence.getEvidenceList()) {
            if (evidence == null) {
                continue;
            }

            if (evidence.isHidden()) {
                continue;
            }

            truthBullets.add(new TruthBullet(evidence));
        }
        System.out.println("Created " + truthBullets.size() + " truth bullets from investigation evidence.");
    }

    public void endTrial() {
        this.activeTrial = null;
        this.activeDebate = null;
        this.currentStepIndex = 0;
        this.active = false;
        this.message = "Trial finished.";
    }

    public void advanceAfterDialogue(DialogueManager dialogueManager) {
        if (!active || dialogueManager.isActive()) {
            return;
        }

        TrialStep step = getCurrentStep();

        if (step != null && step.getType() == TrialState.DIALOGUE) {
            nextStep(dialogueManager);
        }
    }

    public void nextStep(DialogueManager dialogueManager) {
        if (!active || activeTrial == null) {
            return;
        }

        currentStepIndex++;

        if (currentStepIndex >= activeTrial.getSteps().size()) {
            endTrial();
            return;
        }

        beginCurrentStep(dialogueManager);
    }

    private void beginCurrentStep(DialogueManager dialogueManager) {
        TrialStep step = getCurrentStep();

        if (step == null) {
            endTrial();
            return;
        }

        if (step.getType() == TrialState.DIALOGUE) {
            activeDebate = null;
            DialogueScene scene = DialogueLoader.load(step.getPath());
            dialogueManager.startDialogue(scene);
            message = "Dialogue step.";
            return;
        }

        if (step.getType() == TrialState.NONSTOP_DEBATE) {
            activeDebate = TrialLoader.loadDebate(step.getPath());

            if (activeDebate == null) {
                message = "Could not load debate. Skipping step.";
                nextStep(dialogueManager);
                return;
            }

            activeDebate.reset();
            message = "Nonstop Debate! Find the contradiction.";
        }
    }

    public void nextDebateStatement() {
        if (activeDebate != null && !activeDebate.isFinished()) {
            activeDebate.nextStatement();
        }
    }

    public boolean shootCurrentStatement(DialogueManager dialogueManager, boolean hitStatement) {
        if (activeDebate == null || activeDebate.isFinished()) {
            return false;
        }

        if (!hitStatement) {
            message = "MISS!";
            return false;
        }

        boolean correct = activeDebate.checkContradiction(getSelectedTruthBullet());

        if (correct) {
            message = "BREAK!";
            nextStep(dialogueManager);
        } else {
            message = "WRONG!";
            activeDebate.nextStatement();
        }

        return correct;
    }

    public void selectNextTruthBullet() {
        if (truthBullets.isEmpty()) {
            selectedBulletIndex = 0;
            return;
        }

        selectedBulletIndex++;

        if (selectedBulletIndex >= truthBullets.size()) {
            selectedBulletIndex = 0;
        }
    }

    public TrialState getCurrentState() {
        TrialStep step = getCurrentStep();
        return step == null ? null : step.getType();
    }

    public NonStopDebate getActiveDebate() {
        return activeDebate;
    }

    public TruthBullet getSelectedTruthBullet() {
        if (truthBullets.isEmpty()) {
            return null;
        }

        return truthBullets.get(selectedBulletIndex);
    }

    public List<TruthBullet> getTruthBullets() {
        return truthBullets;
    }

    public String getMessage() {
        return message;
    }

    /**
     * @return current trial step, or null if no trial is active
     */
    public TrialStep getCurrentStep() {
        if (!active || activeTrial == null || activeTrial.getSteps() == null) {
            return null;
        }

        if (currentStepIndex < 0 || currentStepIndex >= activeTrial.getSteps().size()) {
            return null;
        }

        return activeTrial.getSteps().get(currentStepIndex);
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