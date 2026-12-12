package org.example.Dialogue;

import org.example.States.ReactionState;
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
    private final Backlog backlog = new Backlog();
    private boolean auto;
    private boolean pauseMusic;
    private String background;
    private javafx.scene.media.AudioClip voice;
    private final Consumer<String> giveItem;
    private BiConsumer<String, Runnable> endVideoHandler = (path, after) -> after.run();
    private Runnable onFinished;
    private boolean choosing;
    private DialogueChoiceEvent.Option giftOption;
    private int selectedOption;

    public DialogueManager() {
        this(id -> {});
    }

    public DialogueManager(Consumer<String> giveItem) {
        this.giveItem = giveItem;
    }

    public void setEndVideoHandler(BiConsumer<String, Runnable> handler) {
        endVideoHandler = handler;
    }

    public void stopVoice() {
        if (voice != null) voice.stop();
        voice = null;
    }

    public boolean isVoicePlaying() { return voice != null && voice.isPlaying(); }

    public Backlog backlog() { return backlog; }

    public java.util.List<Backlog.Entry> visibleHistory() {
        return backlog.withCurrent(choosing ? null : getCurrentLine(), playback.visibleText());
    }

    public static boolean hasVoice(String id) {
        return id != null && !id.isBlank() && DialogueManager.class.getResource("/Sounds/" + id) != null;
    }

    /** Replaying sound must never re-enter the scene, award items or restart typing. */
    public boolean playVoice(String id) {
        stopVoice();
        if (!hasVoice(id)) return false;
        try {
            var resource = DialogueManager.class.getResource("/Sounds/" + id);
            voice = new javafx.scene.media.AudioClip(resource.toExternalForm());
            voice.play();
            return true;
        } catch (RuntimeException | LinkageError exception) {
            LOG.warn("Cannot play dialogue voice {}", id, exception);
            voice = null;
            return false;
        }
    }

    public DialoguePlayback playback() { return playback; }
    public boolean isAuto() { return auto; }
    public boolean pausesMusic() { return pauseMusic; }
    public void toggleAuto() { auto = !auto; }
    public void confirm(long now) {
        if (giftOption != null) return;
        if (choosing) choose(selectedOption);
        else if (active && playback.advance(now)) nextLine();
    }

    public DialogueChoiceEvent pendingChoice() {
        return choosing && giftOption == null ? getCurrentLine().getChoice() : null;
    }

    public DialogueGiftEvent pendingGift() {
        return giftOption == null ? null : giftOption.gift();
    }

    public void cancelGift() {
        giftOption = null;
    }

    public void completeGift(ReactionState reaction) {
        if (giftOption == null) return;
        backlog.append(new Backlog.Entry("You", giftOption.text(), null));
        jumpTo(giftOption.gift().lineFor(reaction, giftOption.nextLineId()));
    }

    public int selectedOption() {
        return selectedOption;
    }

    public void moveChoice(int amount) {
        if (pendingChoice() != null) {
            selectedOption = Math.floorMod(selectedOption + amount, pendingChoice().options().size());
        }
    }

    public boolean choose(int index) {
        var choice = pendingChoice();
        if (choice == null || index < 0 || index >= choice.options().size()) return false;

        var option = choice.options().get(index);
        if (option.gift() == null) {
            backlog.append(new Backlog.Entry("You", option.text(), null));
            jumpTo(option.nextLineId());
        } else {
            selectedOption = index;
            giftOption = option;
        }
        return true;
    }

    private void jumpTo(String id) {
        currentIndex = DialogueValidator.findLine(activeScene.getLines(), id);
        enterLine();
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

        var problems = DialogueValidator.validate(scene);
        if (!problems.isEmpty()) {
            LOG.warn("Cannot start dialogue {}: {}", scene.getId(), String.join(" | ", problems));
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
        var line = getCurrentLine();
        if (line == null || choosing) return;
        backlog.append(Backlog.Entry.from(line, line.getText()));
        if (line.getChoice() != null) {
            choosing = true;
            return;
        }

        var lines = activeScene.getLines();
        String next = line.getNextLineId();
        currentIndex = next == null ? currentIndex + 1 : DialogueValidator.findLine(lines, next);

        if (currentIndex >= lines.size()) {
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
        choosing = false;
        giftOption = null;
        selectedOption = 0;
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
        choosing = false;
        giftOption = null;
        selectedOption = 0;
        var line = getCurrentLine();
        if (line.getBackground() != null) {
            background = line.getBackground().isBlank() ? null : line.getBackground();
        }
        printCurrentLine();
    }

    private void printCurrentLine() {
        DialogueLine curLine = getCurrentLine();

        if (curLine != null) {

            playVoice(curLine.getVoiceId());
            playback.begin(curLine);
            LOG.info("INFO: cur_line: {}", curLine.getText());
        }
    }
}
