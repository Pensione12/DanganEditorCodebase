package org.example.Map.Objects;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.Save.SaveManager;
import org.example.World.GameWorldLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Bed extends GameMapObject implements Interactable, Colideable {
    private static final Logger LOG = LoggerFactory.getLogger(Bed.class);
    private final DialogueScene scene;
    private final int targetXpos;
    private final int targetYpos;

    /**
     * Constuctor
     *
     * @param width  width of object
     * @param height height of object
     * @param x      object position on x
     * @param y      object position on y
     */
    public Bed(double width, double height, double x, double y, int targetXpos, int targetYpos, DialogueScene scene) {
        super(width, height, x, y);
        this.targetYpos = targetYpos;
        this.targetXpos = targetXpos;
        this.scene = scene;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        LOG.info("INFO: Interacting with BED");
        SaveManager.save(interaction.world());

        interaction.world().getDialogueManager().startDialogue(scene);
        advanceDay(interaction);
    }

    @Override
    public void interact(Interaction interaction, Runnable after) {
        SaveManager.save(interaction.world());
        interaction.playDialogue(scene, () -> advanceDay(interaction));
    }

    private void advanceDay(Interaction interaction) {
        interaction.world().getStoryManager().nextDay();

        GameWorldLoader.enterDay(interaction.world(), targetXpos, targetYpos);
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}
