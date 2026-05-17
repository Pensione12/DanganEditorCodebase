package org.example.Map.Characters;

import org.example.Map.Objects.Item;
import org.example.States.SpriteStates;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Player extends GameMapCharacter {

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
    private List<Item> inventory;

    public Player(int width, int height, double x, double y, Map<SpriteStates, String> sprites_path, String name) {
        super(width, height, x, y, sprites_path, name);
        inventory = new ArrayList<>();
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public void addtoInventory(Item item) {
        if (item == null) {
            return;
        }

        if (inventory.contains(item)) {
            return;
        }

        inventory.add(item);
    }

    public boolean removeItemByName(String itemName) {
        if (itemName == null) {
            return false;
        }

        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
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

        for(Item item : inventory) {
            if(item.getName().equalsIgnoreCase(itemName)) {
                return true;
            }
        }

        return false;
    }


}


