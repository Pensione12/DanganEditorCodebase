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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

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
    private ClosingArgument closingArgument;
    private boolean wrongPanel;

    public ClosingArgument getClosingArgument() { return closingArgument; }
    public boolean wasWrongPanel() { return wrongPanel; }

    public void movePanel(int direction) {
        closingArgument.move(direction);
        wrongPanel = false;
    }

    public void confirmPanel(DialogueManager dialogue) {
        if (closingArgument.finished()) {
            continueAfterMinigame(dialogue);
        } else {
            wrongPanel = !closingArgument.place();
            if (wrongPanel) damage(1);
        }
    }

    private int currentStepIndex = 0;
    private boolean active = false;

    private final List<TruthBullet> truthBullets = new ArrayList<>();
    private int selectedBulletIndex = 0;
    private int caseFileIndex;
    private List<TruthBullet> debateBullets = List.of();
    private boolean caseFileOpen;

    private final List<Choice> currentChoices = new ArrayList<>();
    private int selectedChoiceIndex = 0;

    private int health;
    private int maxHealth = TrialData.DEFAULT_MAX_HEALTH;

    private int timeLeft;
    private int maxTime = TrialData.DEFAULT_TIME_LIMIT_SECONDS;

    private SlashRebuttal activeRebuttal;
    private Timeline timer;
    private long roundElapsed;
    private long roundTick;

    public void tickArgumentRound(long now) {
        boolean debatePlaying = activeDebate != null && !activeDebate.isFinished();
        boolean rebuttalPlaying = activeRebuttal != null && !activeRebuttal.isFinished() && activeRebuttal.getInterlude() == null;
        if (caseFileOpen || hasFailed() || (!debatePlaying && !rebuttalPlaying)) {
            if (activeRebuttal != null) activeRebuttal.pauseClock();
            roundTick = 0;
            return;
        }
        if (roundTick != 0) {
            long previousSecond = roundElapsed / 1_000_000_000;
            long elapsed = Math.max(0, now - roundTick);
            roundElapsed += elapsed;
            int passed = (int) (roundElapsed / 1_000_000_000 - previousSecond);
            if (passed > 0) decreaseTime(passed);
            int limit = debatePlaying ? activeDebate.getTimeLimitMs() : 0;
            if (limit > 0 && roundElapsed >= limit * 1_000_000L) setTimeLeft(0);
            if (debatePlaying && !hasFailed()) activeDebate.tick(elapsed);
        }
        roundTick = now;
        if (rebuttalPlaying && !hasFailed()) activeRebuttal.tick(now);
    }


    public void initTrial(String trialPath, DialogueManager dialogueManager, EvidenceManager investigationEvidence) {
        LOG.info("INFO: Starting trial...\n {}", trialPath);
        startTrial(TrialLoader.load(trialPath), dialogueManager, investigationEvidence);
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
        startTrial(trial, dialogueManager, null);
    }

    private void startTrial(TrialData trial, DialogueManager dialogueManager, EvidenceManager investigationEvidence) {
        if (trial == null || trial.getSteps() == null || trial.getSteps().isEmpty()) {
            LOG.warn("WARNING: Cannot start an empty trial");
            return;
        }

        createTruthBullets(trial, investigationEvidence);
        beginTrial(trial, dialogueManager);
    }

    private void beginTrial(TrialData trial, DialogueManager dialogueManager) {
        activeTrial = trial;
        currentStepIndex = 0;
        active = true;
        activeDebate = null;
        selectedBulletIndex = 0;
        maxHealth = trial.getMaxHealth();
        maxTime = trial.getTimeLimitSeconds();
        resetTrialStats();

        startTrialTimer(dialogueManager);
        beginCurrentStep(dialogueManager);
    }

    private void createTruthBullets(TrialData trial, EvidenceManager investigationEvidence) {
        List<Evidence> evidence = new ArrayList<>();
        if (investigationEvidence != null) {
            evidence.addAll(investigationEvidence.getEvidenceList());
        }
        evidence.addAll(trial.getStartingEvidence());

        truthBullets.clear();
        Set<String> addedIds = new HashSet<>();
        for (Evidence entry : evidence) {
            if (entry == null || entry.isHidden() || entry.getId() == null || entry.getId().isBlank()) {
                continue;
            }
            if (addedIds.add(entry.getId())) {
                truthBullets.add(new TruthBullet(entry));
            }
        }
        LOG.info("Created {} truth bullets", truthBullets.size());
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
        this.activeRebuttal = null;
        this.closingArgument = null;
        this.currentStepIndex = 0;
        this.active = false;
        caseFileOpen = false;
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
        caseFileOpen = false;
        TrialStep step = getCurrentStep();

        if (step == null) {
            endTrial();
            return;
        }
        LOG.info("INFO: Current step...{}", step.getType());
        closingArgument = null;
        activeRebuttal = null;
        roundElapsed = roundTick = 0;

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
            debateBullets = truthBullets.stream().filter(activeDebate::allowsEvidence).toList();
            selectedBulletIndex = 0;
        }

        if (step.getType() == TrialState.REBUTTAL) {
            activeDebate = null;
            activeRebuttal = TrialLoader.loadRebuttal(step.getPath());
            if (activeRebuttal == null) {
                nextStep(dialogueManager);
                return;
            }
            String required = activeRebuttal.getRequiredEvidenceId();
            if (truthBullets.stream().noneMatch(bullet -> bullet.getEvidenceId().equals(required))) {
                LOG.warn("Skipping rebuttal {} because evidence {} is missing", step.getPath(), required);
                nextStep(dialogueManager);
                return;
            }
            activeRebuttal.reset();
            selectedBulletIndex = 0;
            return;
        }

        if (step.getType() == TrialState.CLOSING_ARGUMENT) {
            activeDebate = null;
            try {
                closingArgument = new ClosingArgument(step.getPanels());
            } catch (IllegalArgumentException exception) {
                LOG.warn("Skipping closing argument at step {}. {}", currentStepIndex + 1, exception.getMessage());
                nextStep(dialogueManager);
                return;
            }
            wrongPanel = false;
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

    public enum ShotResult {
        CORRECT, WRONG_EVIDENCE, HIT_TEXT, MISSED
    }

    public ShotResult shootCurrentStatement(boolean hitText, boolean hitWeakPoint) {
        if (activeDebate == null || activeDebate.isFinished()) {
            return ShotResult.MISSED;
        }

        if (!hitWeakPoint || !activeDebate.isTargetOpen()) {
            return hitText ? ShotResult.HIT_TEXT : ShotResult.MISSED;
        }

        boolean correct = activeDebate.checkContradiction(getSelectedTruthBullet());
        if(correct) {
            return ShotResult.CORRECT;
        }

        return ShotResult.WRONG_EVIDENCE;
    }

    /**
     * Continues the trial after a minigame step is completed.
     * This is used after nonstop debate or choice selection.
     * The manager advances to next step
     *
     * @param dialogueManager dialogue manager used if the next step starts dialogue
     */
    public void continueAfterMinigame(DialogueManager dialogueManager) {
        String nextId = activeDebate == null ? null : activeDebate.getNextEventId();
        if (nextId != null && activeTrial != null) {
            var steps = activeTrial.getSteps();
            for (int i = 0; i < steps.size(); i++) {
                if (nextId.equals(steps.get(i).getId())) {
                    currentStepIndex = i;
                    beginCurrentStep(dialogueManager);
                    return;
                }
            }
        }
        nextStep(dialogueManager);
    }

    public void selectNextTruthBullet() {
        moveEvidenceSelection(1);
    }

    public void moveEvidenceSelection(int direction) {
        int size = caseFileOpen ? truthBullets.size() : getTruthBullets().size();
        if (size == 0 || direction == 0) return;
        int step = Integer.signum(direction);
        if (caseFileOpen) {
            caseFileIndex = Math.floorMod(caseFileIndex + step, size);
        } else {
            selectedBulletIndex = Math.floorMod(selectedBulletIndex + step, size);
        }
    }

    public void selectEvidence(int index) {
        if (caseFileOpen && index >= 0 && index < truthBullets.size()) {
            caseFileIndex = index;
        }
    }

    public List<TruthBullet> getTruthBullets() {
        return activeDebate == null ? java.util.Collections.unmodifiableList(truthBullets) : debateBullets;
    }

    public List<TruthBullet> getAllTruthBullets() {
        return java.util.Collections.unmodifiableList(truthBullets);
    }

    public TruthBullet getInspectedTruthBullet() {
        return caseFileOpen ? truthBullets.get(caseFileIndex) : null;
    }

    public boolean canEquipInspectedBullet() {
        return caseFileOpen && getTruthBullets().contains(getInspectedTruthBullet());
    }

    public void confirmCaseFile() {
        if (canEquipInspectedBullet()) {
            selectedBulletIndex = getTruthBullets().indexOf(getInspectedTruthBullet());
        }
        setCaseFileOpen(false);
    }

    public boolean isCaseFileOpen() {
        return caseFileOpen;
    }

    public void setCaseFileOpen(boolean open) {
        boolean wasOpen = caseFileOpen;
        boolean argumentPlaying = (activeDebate != null && !activeDebate.isFinished())
                || (activeRebuttal != null && !activeRebuttal.isFinished() && activeRebuttal.getInterlude() == null);
        caseFileOpen = open && argumentPlaying && !truthBullets.isEmpty();
        if (caseFileOpen && !wasOpen) {
            roundTick = 0;
            if (activeRebuttal != null) activeRebuttal.pauseClock();
            caseFileIndex = Math.max(0, truthBullets.indexOf(getSelectedTruthBullet()));
        }
    }

    public String getCurrentMusic() {
        TrialStep step = getCurrentStep();
        if (step == null) return null;
        String music = step.getMusic();
        return music == null || music.isBlank() ? activeTrial.getMusic() : music;
    }

    public TrialState getCurrentState() {
        TrialStep step = getCurrentStep();
        return step == null ? null : step.getType();
    }

    public SlashRebuttal getActiveRebuttal() {
        return activeRebuttal;
    }

    public SlashRebuttal.Strike slashRebuttal(int section, boolean hitTarget, boolean useEvidence) {
        if (activeRebuttal == null || caseFileOpen || hasFailed()) return SlashRebuttal.Strike.MISS;
        TruthBullet bullet = useEvidence ? getSelectedTruthBullet() : null;
        var result = activeRebuttal.strike(section, hitTarget, bullet == null ? null : bullet.getEvidenceId());
        if (result == SlashRebuttal.Strike.DEFLECTED) damage(1);
        return result;
    }

    public NonStopDebate getActiveDebate() {
        return activeDebate;
    }

    public TruthBullet getSelectedTruthBullet() {
        var bullets = getTruthBullets();
        return bullets.isEmpty() ? null : bullets.get(Math.min(selectedBulletIndex, bullets.size() - 1));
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

    public boolean hasFailed() {
        return active && (isDead() || isTimeUp());
    }

    public void retry(DialogueManager dialogue) {
        if (!hasFailed()) return;
        dialogue.endDialogue();
        beginTrial(activeTrial, dialogue);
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
        if (caseFileOpen) return false;
        return this.getCurrentState() == TrialState.CHOICE
                || (getCurrentState() == TrialState.CLOSING_ARGUMENT && !closingArgument.finished());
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
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (!dialogueManager.isActive() && shouldDecreaseTotalTime()) {
                decreaseTime(1);
            }
            if (hasFailed()) stopTrialTimer();
        }));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }

    public void stopTrialTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }
}
