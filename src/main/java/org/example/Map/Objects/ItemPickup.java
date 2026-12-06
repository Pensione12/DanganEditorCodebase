package org.example.Map.Objects;

import org.example.Inventory.InventoryItem;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class ItemPickup extends GameMapObject implements Interactable {
    private final int placementId;
    private final InventoryItem item;
    private boolean pickedUp;

    public ItemPickup(int placementId, double width, double height, double x, double y, InventoryItem item) {
        super(width, height, x, y);
        this.placementId = placementId;
        this.item = item;
    }

    public int placementId() {
        return placementId;
    }

    public InventoryItem item() {
        return item;
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public void markPickedUp() {
        pickedUp = true;
    }

    @Override
    public boolean canBeInteracted() {
        return !pickedUp;
    }

    @Override
    public void interact(Interaction interaction) {
        interact(interaction, () -> {});
    }

    @Override
    public void interact(Interaction interaction, Runnable after) {
        if (!pickedUp && interaction.player().addItem(item)) {
            markPickedUp();
            after.run();
        }
    }
}
