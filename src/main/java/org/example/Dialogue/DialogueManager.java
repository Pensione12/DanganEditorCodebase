package org.example.Dialogue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages the currently active dialogue scene and its progression
 */
public class DialogueManager {
    private static final Logger LOG = LoggerFactory.getLogger(DialogueManager.class);

    private DialogueScene activeScene;
    private int currentIndex = 0;
    private boolean active = false;
    private final DialoguePlayback playback = new DialoguePlayback();
    private final java.util.List<DialogueLine> history = new java.util.ArrayList<>();
    private boolean auto;
    private boolean journal;
    private int historyIndex;
    private long journalStarted;
    private javafx.scene.media.AudioClip voice;

    private void stopVoice() {
        if (voice != null) voice.stop();
        voice = null;
    }

    public boolean isVoicePlaying() { return voice != null && voice.isPlaying(); }
    public long playbackTime(long now) { return journal ? journalStarted : now; }

    public DialoguePlayback playback() { return playback; }
    public boolean isAuto() { return auto; }
    public void toggleAuto() { auto = !auto; }
    public boolean isJournalOpen() { return journal; }
    public void toggleJournal() {
        journal = !journal;
        long now = System.nanoTime();
        if (journal) journalStarted = now;
        else playback.delay(now - journalStarted);
        historyIndex = history.size() - 1;
    }
    public void scrollJournal(int delta) {
        if (!history.isEmpty()) historyIndex = Math.clamp(historyIndex + delta, 0, history.size() - 1);
    }
    public DialogueLine journalLine() {
        return history.isEmpty() ? null : history.get(historyIndex);
    }
    public void confirm(long now) {
        if (!journal && playback.advance(now)) nextLine();
    }

    /**
     * Starts sequence of {@link DialogueLine} using DialogueScene
     * @param scene Dialougescene to begin
     */
    public void startDialogue(DialogueScene scene) {
        if (scene == null || scene.getLines() == null || scene.getLines().isEmpty()) {
            return;
        }

        this.activeScene = scene;
        this.currentIndex = 0;
        this.active = true;

        printCurrentLine();
    }

    /**
     * Moves to next line, with help of
     * if reached end, will ignore and inform
     */
    public void nextLine() {
        if (!active || activeScene == null) {
            return;
        }

        currentIndex++;

        if (currentIndex >= activeScene.getLines().size()) {
            endDialogue();
        }

        printCurrentLine();
    }

    public DialogueLine getCurrentLine() {
        if (!active || activeScene == null) {
            return null;
        }

        if (currentIndex < 0 || currentIndex >= activeScene.getLines().size()) {
            return null;
        }

        return activeScene.getLines().get(currentIndex);
    }

    /**
     * Ends dialogue sequence and scene
     */
    public void endDialogue() {
        stopVoice();
        active = false;
        journal = false;
        activeScene = null;
        currentIndex = 0;
    }

    public boolean isActive() {
        return active;
    }

    public DialogueScene getActiveScene() {
        return activeScene;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    private void printCurrentLine() {
        DialogueLine curLine = getCurrentLine();

        if (curLine != null) {
            stopVoice();
            if (curLine.getVoiceId() != null) {
                var resource = DialogueManager.class.getResource("/Sounds/" + curLine.getVoiceId());
                if (resource != null) {
                    try {
                        voice = new javafx.scene.media.AudioClip(resource.toExternalForm());
                        voice.play();
                    } catch (RuntimeException exception) {
                        LOG.warn("Cannot play dialogue voice {}", curLine.getVoiceId(), exception);
                    }
                }
            }
            history.add(curLine);
            playback.begin(curLine);
            LOG.info("INFO: cur_line: {}", curLine.getText());
        }
    }
}
