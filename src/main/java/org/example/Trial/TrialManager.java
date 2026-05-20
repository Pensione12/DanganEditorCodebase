package org.example.Trial;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueManager;
import org.example.Dialogue.DialogueScene;
import org.example.States.TrialState;
import org.example.Trial.Loader.ChoiceData;
import org.example.Trial.Loader.TrialData;
import org.example.Trial.Loader.TrialLoader;
import org.example.Trial.Loader.TrialStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import javafx.concurrent.Task;

/**
 * Controls class trial progression and trial-specific gameplay state.
 * The trial manager owns the active trial data, current trial step, nonstop
 * debate state, choice state, truth bullets, health, timer, and flags used to
 * determine when a trial has finished.
 * Input controllers call this manager to advance trial dialogue,
 * continue after minigames, and apply damage or healing.
 */
public class TrialManager {
    private static final Logger LOG = LoggerFactory.getLogger(TrialManager.class);

    private TrialData activeTrial;
    private NonStopDebate activeDebate;
    private ChoiceData activeChoice;

    private int currentStepIndex = 0;
    private boolean active = false;

    private final List<TruthBullet> truthBullets = new ArrayList<>();
    private int selectedBulletIndex = 0;

    private final List<Choice> currentChoices = new ArrayList<>();
    private int selectedChoiceIndex = 0;

    private int health;
    private final int maxHealth = 8;

    private int timeLeft;
    private final int maxTime = 300;

    private Task<Void> timerTask;
    private Thread timerThread;


    public void initTrial(String trialPath, DialogueManager dialogueManager, EvidenceManager investigationEvidence) {
        LOG.info("INFO: Starting trial...\n {}", trialPath);
        TrialData trial = TrialLoader.load(trialPath);
        createTruthBulletsFromEvidence(investigationEvidence);
        startTrial(trial, dialogueManager);
    }

    /**
     * Starts a class trial from the first step.
     * This method stores the active trial, resets trial progress, prepares trial
     * stats, creates truth bullets from available evidence, and begins the first
     * trial step.
     *
     * @param trial trial data loaded from JSON
     */
    public void startTrial(TrialData trial, DialogueManager dialogueManager) {
        if (trial == null || trial.getSteps() == null || trial.getSteps().isEmpty()) {
            LOG.warn("WARNING: Cannot start an empty trial");
            return;
        }

        this.activeTrial = trial;
        this.currentStepIndex = 0;
        this.active = true;
        this.activeDebate = null;
        this.health = maxHealth;
        this.timeLeft = maxTime;

        startTrialTimer(dialogueManager);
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
        LOG.info("INFO: Created {} truth bullets from investigation evidence", truthBullets.size());
    }

    public int getSelectedChoiceIndex() {
        return selectedChoiceIndex;
    }

    /**
     * Ends the active trial and marks it as finished.
     * The active trial is cleared, the step index is reset, and the finished flag
     * is enabled so the game controller can advance the story chapter.
     */
    public void endTrial() {
        this.activeTrial = null;
        this.activeDebate = null;
        this.currentStepIndex = 0;
        this.active = false;
        stopTrialTimer();
    }


    /**
     * Advances the trial after trial dialogue has finished.
     * This should be called after the active dialogue manager becomes inactive.
     * If the current trial step was dialogue, the trial proceeds to the next step.
     * @param dialogueManager dialogue manager used to check whether dialogue ended
     */
    public void advanceAfterDialogue(DialogueManager dialogueManager) {
        if (!active || dialogueManager.isActive()) {
            return;
        }

        TrialStep step = getCurrentStep();

        if (step != null && step.getType() == TrialState.DIALOGUE) {
            nextStep(dialogueManager);
        }
    }

    /**
     * Advances the trial to the next step.
     * If there are no more steps, the trial is ended and marked as finished.
     * Otherwise the next step is started based on its json when it was loaded
     */
    public void nextStep(DialogueManager dialogueManager) {
        LOG.info("INFO: Next statement...");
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
        LOG.info("INFO: Current step...{}", getCurrentStep().getType());

        if (step == null) {
            endTrial();
            return;
        }

        if (step.getType() == TrialState.DIALOGUE) {
            activeDebate = null;
            DialogueScene scene = DialogueLoader.load(step.getPath());
            dialogueManager.startDialogue(scene);
            return;
        }

        if (step.getType() == TrialState.NONSTOP_DEBATE) {
            activeDebate = TrialLoader.loadDebate(step.getPath());

            if (activeDebate == null) {
                nextStep(dialogueManager);
                return;
            }

            activeDebate.reset();
        }

        if (step.getType() == TrialState.CHOICE) {
            activeDebate = null;

            activeChoice = TrialLoader.loadChoice(step.getPath());

            currentChoices.clear();
            selectedChoiceIndex = 0;

            if (activeChoice == null
                    || activeChoice.getChoices() == null
                    || activeChoice.getChoices().isEmpty()) {
                nextStep(dialogueManager);
                return;
            }

            currentChoices.addAll(activeChoice.getChoices());
        }
    }

    public void nextDebateStatement() {
        if (activeDebate != null && !activeDebate.isFinished()) {
            activeDebate.nextStatement();
        }
    }

    public boolean shootCurrentStatement(boolean hitStatement) {
        if (activeDebate == null || activeDebate.isFinished()) {
            return false;
        }

        if (!hitStatement) {
            return false;
        }
        return activeDebate.checkContradiction(getSelectedTruthBullet());
    }

    /**
     * Continues the trial after a minigame step is completed.
     * This is used after nonstop debate or choice selection.
     * The manager advances to next step
     *
     * @param dialogueManager dialogue manager used if the next step starts dialogue
     */
    public void continueAfterMinigame(DialogueManager dialogueManager) {
        nextStep(dialogueManager);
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
        return step.getType();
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

    public String getChoiceQuestion() {
        if (activeChoice == null || activeChoice.getQuestion() == null) {
            return "";
        }

        return activeChoice.getQuestion();
    }

    public void moveChoiceUp() {
        if (currentChoices.isEmpty()) {
            return;
        }

        selectedChoiceIndex--;

        if (selectedChoiceIndex < 0) {
            selectedChoiceIndex = currentChoices.size() - 1;
        }
    }

    public void moveChoiceDown() {
        if (currentChoices.isEmpty()) {
            return;
        }

        selectedChoiceIndex++;

        if (selectedChoiceIndex >= currentChoices.size()) {
            selectedChoiceIndex = 0;
        }
    }

    public Choice confirmChoice() {
        if (currentChoices.isEmpty()) {
            return null;
        }

        Choice selected = currentChoices.get(selectedChoiceIndex);

        selectedChoiceIndex = 0;
        return selected;
    }

    public List<Choice> getCurrentChoices() {
        return currentChoices;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    public void damage(int amount) {
        setHealth(health - amount);
    }

    public void heal(int amount) {
        setHealth(health + amount);
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getTimeLeft() {
        return timeLeft;
    }

    public int getMaxTime() {
        return maxTime;
    }

    public void setTimeLeft(int timeLeft) {
        this.timeLeft = Math.max(0, Math.min(timeLeft, maxTime));
    }

    public void decreaseTime(int amount) {
        setTimeLeft(timeLeft - amount);
    }

    private boolean shouldDecreaseTotalTime() {
        return this.getCurrentState() == TrialState.NONSTOP_DEBATE
                || this.getCurrentState() == TrialState.CHOICE;
    }

    public boolean isTimeUp() {
        return timeLeft <= 0;
    }

    public void resetTrialStats() {
        health = maxHealth;
        timeLeft = maxTime;
    }

    public void startTrialTimer(DialogueManager dialogueManager) {
        stopTrialTimer();

        timerTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                LOG.info("INFO: Thread is up to count");
                while (!isCancelled()) {
                    Thread.sleep(1000);

                    if (isCancelled()) {
                        break;
                    }

                    Platform.runLater(() -> {
                        if (!dialogueManager.isActive() && shouldDecreaseTotalTime()) {
                            decreaseTime(1);
                        }

                        if (isTimeUp()) {
                            LOG.info("INFO: Time is up. Thread goes sleeping");
                            stopTrialTimer();
                        }
                    });
                }

                return null;
            }
        };

        timerThread = new Thread(timerTask);
        timerThread.setDaemon(true);
        timerThread.start();
    }

    public void stopTrialTimer() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }

        timerThread = null;
    }
}