package org.example.Dialogue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Manages the currently active dialogue scene and its progression
 */
public class DialogueManager {
    private static final Logger LOG = LoggerFactory.getLogger(DialogueManager.class);

    private DialogueScene activeScene;
    private int currentIndex = 0;
    private boolean active = false;
    private final DialoguePlayback playback = new DialoguePlayback();
    private boolean auto;
    private boolean pauseMusic;
    private String background;
    private javafx.scene.media.AudioClip voice;
    private final Consumer<String> giveItem;
    private BiConsumer<String, Runnable> endVideoHandler = (path, after) -> after.run();
    private Runnable onFinished;

    public DialogueManager() {
        this(id -> {});
    }

    public DialogueManager(Consumer<String> giveItem) {
        this.giveItem = giveItem;
    }

    public void setEndVideoHandler(BiConsumer<String, Runnable> handler) {
        endVideoHandler = handler;
    }

    private void stopVoice() {
        if (voice != null) voice.stop();
        voice = null;
    }

    public boolean isVoicePlaying() { return voice != null && voice.isPlaying(); }

    public DialoguePlayback playback() { return playback; }
    public boolean isAuto() { return auto; }
    public boolean pausesMusic() { return pauseMusic; }
    public void toggleAuto() { auto = !auto; }
    public void confirm(long now) {
        if (playback.advance(now)) nextLine();
    }

    /**
     * Starts sequence of {@link DialogueLine} using DialogueScene
     * @param scene Dialougescene to begin
     */
    public void startDialogue(DialogueScene scene) {
        startDialogue(scene, () -> {});
    }

    /** Runs after a completed dialogue and its optional ending video. */
    public boolean startDialogue(DialogueScene scene, Runnable after) {
        return startDialogue(scene, after, false);
    }

    public boolean startDialogue(DialogueScene scene, Runnable after, boolean pauseMusic) {
        if (scene == null || scene.getLines() == null || scene.getLines().isEmpty()) {
            return false;
        }

        this.activeScene = scene;
        this.currentIndex = 0;
        this.active = true;
        this.background = null;
        this.onFinished = after;
        this.pauseMusic = pauseMusic;

        enterLine();
        return true;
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
            String reward = activeScene.getRewardItemId();
            String video = activeScene.getEndVideo();
            var after = onFinished;
            endDialogue();
            if (reward != null && !reward.isBlank()) {
                giveItem.accept(reward);
            }
            if (video != null && !video.isBlank()) endVideoHandler.accept(video, after);
            else after.run();
            return;
        }

        enterLine();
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
        activeScene = null;
        onFinished = null;
        pauseMusic = false;
        background = null;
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

    public String getBackground() { return background; }


    private void enterLine() {
        var line = getCurrentLine();
        if (line.getBackground() != null) {
            background = line.getBackground().isBlank() ? null : line.getBackground();
        }
        stopVoice();
        printCurrentLine();
    }

    private void printCurrentLine() {
        DialogueLine curLine = getCurrentLine();

        if (curLine != null) {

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
            playback.begin(curLine);
            LOG.info("INFO: cur_line: {}", curLine.getText());
        }
    }
}
