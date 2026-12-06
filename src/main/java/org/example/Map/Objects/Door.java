package org.example.Map.Objects;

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

    private final int placementId;
    private final String targetmapID;
    private final int targetXpos;
    private final int targetYpos;
    private boolean isLocked;
    private final String requiredKeyName;
    private final String requiredKeyId;
    private final DialogueScene ds;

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
        this(0, width, height, x, y, targetmapID, targetXpos, targetYpos, isLocked, requiredKeyName, null, ds);
    }

    public Door(int placementId, double width, double height, double x, double y,
                String targetmapID, int targetXpos, int targetYpos, boolean isLocked,
                String requiredKeyName, String requiredKeyId, DialogueScene ds) {
        super(width, height, x, y);
        this.placementId = placementId;
        this.targetmapID = targetmapID;
        this.targetYpos = targetYpos;
        this.targetXpos = targetXpos;
        this.isLocked = isLocked;
        this.requiredKeyName = requiredKeyName;
        this.requiredKeyId = requiredKeyId;
        this.ds = ds;
    }

    public int placementId() {
        return placementId;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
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
        interact(interaction, () -> {});
    }

    @Override
    public void interact(Interaction interaction, Runnable after) {
        var world = interaction.world();
        boolean changesMap = !"NULL".equalsIgnoreCase(targetmapID);
        if (changesMap && world.getMaps().get(targetmapID) == null) {
            LOG.error("Door target map not found: {}", targetmapID);
            return;
        }

        if (isLocked()) {
            boolean usedKey = requiredKeyId == null
                    ? interaction.player().removeItemByName(requiredKeyName)
                    : interaction.player().removeItemById(requiredKeyId);
            if (!usedKey) {
                world.getDialogueManager().startDialogue(ds);
                return;
            }
            setLocked(false);
        }

        if (changesMap) {
            world.changeMap(targetmapID, targetXpos, targetYpos);
        }
        after.run();
    }

}
