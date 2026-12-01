package org.example.Map.Characters;

import org.example.Inventory.InventoryItem;
import org.example.States.SpriteStates;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Player extends GameMapCharacter {
    private static final double STEPS_PER_SECOND = 3.4;

    private final List<InventoryItem> inventory;
    private boolean facingLeft;
    private double walkPhase;

    /**
     * Constructor for NPC
     *
     * @param width character width
     * @param height character height
     * @param x characters position on x
     * @param y characters position on y
     * @param sprites_path dictionary containing path for sprite and its corresponding State
     * @param name name of player
     */
    public Player(int width, int height, double x, double y, Map<SpriteStates, String> sprites_path, String name) {
        super(width, height, x, y, sprites_path, name);
        inventory = new ArrayList<>();
    }

    public void updateWalk(double dx, double dy, double elapsed) {
        if (dx != 0) {
            facingLeft = dx < 0;
        }
        if (dx == 0 && dy == 0) {
            walkPhase = 0;
            setState(SpriteStates.STILL);
            return;
        }
        walkPhase = (walkPhase + elapsed * STEPS_PER_SECOND) % 1;
        setState(walkPhase < 0.55 ? SpriteStates.WALK1 : SpriteStates.WALK2);
    }

    public boolean isFacingLeft() {
        return facingLeft;
    }

    public double getWalkLift() {
        return 1.4 * Math.sin(Math.PI * walkPhase);
    }

    public List<InventoryItem> getInventory() {
        return inventory;
    }

    public boolean addItem(InventoryItem item) {
        if (item == null || inventory.stream().anyMatch(owned -> owned.id().equals(item.id()))) {
            return false;
        }

        return inventory.add(item);
    }

    public boolean removeItemById(String id) {
        for (var iterator = inventory.iterator(); iterator.hasNext();) {
            if (iterator.next().id().equals(id)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeItemByName(String itemName) {
        if (itemName == null) {
            return false;
        }

        for (InventoryItem item : inventory) {
            if (item.name().equals(itemName)) {
                inventory.remove(item);
                return true;
            }
        }

        return false;
    }

    public boolean hasItem(String itemName) {
        if(itemName == null) {
            return false;
        }

        for (InventoryItem item : inventory) {
            if(item.name().equalsIgnoreCase(itemName)) {
                return true;
            }
        }

        return false;
    }


}


