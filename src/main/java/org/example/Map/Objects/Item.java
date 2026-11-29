package org.example.Map.Objects;

import org.example.Map.Interactable;
import org.example.Map.Interaction;


/**
 * Represents an item on the map
 * Items can be interacted with by the player
 * They can be picked up
 */
public class Item extends GameMapObject implements Interactable {

    private final String name;
    private boolean pickedUp = false;
    private final ItemType type;

    private final String image;
    private final String description;

    /**
     * Constructor of item
     *
     * @param width item width
     * @param height item height
     * @param x item position on x
     * @param y item position on y
     * @param name item name
     * @param type item type {@link ItemType}
     */
    public Item(double width, double height, double x, double y, String name, ItemType type, String image) {
        this(width, height, x, y, name, type, image, "");
    }

    public Item(double width, double height, double x, double y, String name, ItemType type, String image, String description) {
        super(width, height, x, y);
        this.description = description == null ? "" : description;
        this.name = name;
        this.type = type;
        this.image = image;
    }

    /**
     * Items do not block movement.
     */
    @Override
    public boolean blocksMovement() {
        return false;
    }

    /**
     * You cant pick item once you already did, blocks multiple pickups.
     */
    @Override
    public boolean canBeInteracted() {
        return !pickedUp;
    }

    /**
     * Item implements interface {@link Interactable}, so it has interaction.
     * Interaction with Item, lets player pick it up
     *
     * @param interaction typeof Interaction
     * interaction connects player and model and allows us to call interact methods.
     */
    @Override
    public void interact(Interaction interaction) {
        if (pickedUp) {
            return;
        }

        pickedUp = true;
        interaction.player().addtoInventory(this);
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public String getName() {
        return name;
    }

    public ItemType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }
}
