package org.example.Map.Objects;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class DialogueTrigger extends GameMapObject implements Interactable {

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
        System.out.println(scene.getLines());
        System.out.println("Printing");
        interaction.world().getDialogueManager().startDialogue(scene);
    }
}
