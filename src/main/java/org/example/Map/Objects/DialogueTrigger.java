package org.example.Map.Objects;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DialogueTrigger extends GameMapObject implements Interactable {
    private static final Logger LOG = LoggerFactory.getLogger(DialogueTrigger.class);
    private final DialogueScene scene;

    /**
     * Constuctor
     *
     * @param width  width of object
     * @param height height of object
     * @param x      object position on x
     * @param y      object position on y
     */
    public DialogueTrigger(double width, double height, double x, double y, DialogueScene dialogueScene) {
        super(width, height, x, y);
        this.scene = dialogueScene;
    }

    public DialogueScene getScene() {
        return scene;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        interact(interaction, () -> {});
    }

    @Override
    public void interact(Interaction interaction, Runnable after) {
        LOG.info("INFO: Interacting with DIALOGUETRIGGER");
        interaction.playDialogue(scene, after);
    }
}
