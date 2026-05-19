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
        active = false;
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
            LOG.info("INFO: cur_line: {}", curLine.getText());
        }
    }
}
