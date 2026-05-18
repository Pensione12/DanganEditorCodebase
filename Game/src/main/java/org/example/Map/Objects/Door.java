package org.example.Map.Objects;

import org.example.Dialogue.DialogueManager;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Represents a door on the map
 * Allows to travel across different maps
 * Each door contains information about the target map and the position where to spawn
 * after interacting
 */
public class Door extends GameMapObject implements Interactable, Colideable {
    private static final Logger LOG = LoggerFactory.getLogger(Door.class);

    private final String targetmapID;
    private final int targetXpos;
    private final int targetYpos;
    private boolean isLocked;
    private String requiredKeyName;
    private DialogueScene ds;

    /**
     * Constructor of door
     *
     * @param width door width
     * @param height door heigh
     * @param x door position on x
     * @param y door position on y
     * @param targetmapID ID of the destination map
     * @param targetXpos target X tile position
     * @param targetYpos target Y tile position
     */
    public Door(double width, double height, double x, double y,
                String targetmapID, int targetXpos, int targetYpos, boolean isLocked, String requiredKeyName, DialogueScene ds) {
        super(width, height, x, y);
        this.targetmapID = targetmapID;
        this.targetYpos = targetYpos;
        this.targetXpos = targetXpos;
        this.isLocked = isLocked;
        this.requiredKeyName = requiredKeyName;
        this.ds = ds;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getTargetXpos() {
        return targetXpos;
    }

    public String getTargetmapID() {
        return targetmapID;
    }

    public int getTargetYpos() {
        return targetYpos;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    /**
     * Doors block movement
     * For it to not block the movement set it do true
     */
    @Override
    public boolean blocksMovement() {
        return true;
    }

    /**
     * Door implements {@link Interactable}
     * so it triggers map switch and allows to move around different maps
     * @param interaction typeof Interaction
     * interaction connects player and model and allows us to call interact methods
     */
    @Override
    public void interact(Interaction interaction) {
        LOG.info("Interacting with DOOR");

        if (isLocked()) {
            LOG.info("DOOR is locked");
            if (hasRequiredKey(interaction)) {
                setLocked(false);
                boolean deleted = interaction.player().removeItemByName(requiredKeyName);

                if(deleted) {
                    LOG.info("INFO: Deleted items from inventory after interacting with DOOR");
                } else {
                    LOG.error("ERROR: failed to delete items from inventory after interacting with DOOR");
                }

            } else {
                LOG.info("INFO: Can't open a door");
                interaction.world().getDialogueManager().startDialogue(ds);
                return;
            }
        }

        if(!(this.targetmapID.equalsIgnoreCase("NULL"))) {
            interaction.world().changeMap(targetmapID, targetXpos, targetYpos);
        }
    }


    private boolean hasRequiredKey(Interaction interaction) {
        if (requiredKeyName == null) {
            LOG.error("ERROR: RequiredKeyName is null");
            return false;
        }

        return interaction.player().getInventory().stream().anyMatch(item -> item.getName().equals(requiredKeyName));
    }

}