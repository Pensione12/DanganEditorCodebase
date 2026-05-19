package org.example.Map.Objects;

import javafx.scene.image.WritableImage;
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
        //save
        SaveManager.save(interaction.world());

        //interact (dialogue/chngemap)
        interaction.world().getDialogueManager().startDialogue(scene);
        interaction.world().nextDay();

        interaction.world().getStoryManager().nextDay();

        String path = interaction.world().getStoryManager().getRoot();
        GameWorldLoader.loadDay(interaction.world());
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}
