package org.example.Dialogue;

import org.example.States.ReactionState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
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
            jumpTo(option.nextLineId());
        } else {
            selectedOption = index;
            giftOption = option;
        }
        return true;
    }

    private void jumpTo(String id) {
        currentIndex = findLine(activeScene.getLines(), id);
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

        if (!validateBranches(scene)) return false;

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
        if (line.getChoice() != null) {
            choosing = true;
            return;
        }

        var lines = activeScene.getLines();
        String next = line.getNextLineId();
        currentIndex = next == null ? currentIndex + 1 : findLine(lines, next);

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


    private static boolean validateBranches(DialogueScene scene) {
        var lines = scene.getLines();
        for (var line : lines) {
            if (line.getNextLineId() != null && findLine(lines, line.getNextLineId()) < 0) {
                LOG.warn("Dialogue {} has an invalid nextLineId: {}", scene.getId(), line.getNextLineId());
                return false;
            }
            var choice = line.getChoice();
            if (choice != null && (choice.options() == null || choice.options().isEmpty()
                    || choice.options().stream().anyMatch(option -> option == null || option.text() == null
                            || option.text().isBlank() || findLine(lines, option.nextLineId()) < 0
                            || !validateGift(option.gift(), lines)))) {
                LOG.warn("Dialogue {} has an invalid choice on line: {}", scene.getId(), line.getId());
                return false;
            }
        }
        return true;
    }

    private static boolean validateGift(DialogueGiftEvent gift, List<DialogueLine> lines) {
        if (gift == null) return true;
        if (gift.recipient() == null || gift.recipient().isBlank()) return false;
        return gift.reactionLines() == null || gift.reactionLines().entrySet().stream()
                .allMatch(entry -> entry.getKey() != null && findLine(lines, entry.getValue()) >= 0);
    }

    private static int findLine(List<DialogueLine> lines, String id) {
        if (id == null || id.isBlank()) return -1;

        int match = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (!id.equals(lines.get(i).getId())) continue;
            if (match >= 0) return -1;
            match = i;
        }
        return match;
    }

    private void enterLine() {
        choosing = false;
        giftOption = null;
        selectedOption = 0;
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
