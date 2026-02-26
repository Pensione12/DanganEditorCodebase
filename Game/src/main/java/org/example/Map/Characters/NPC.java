package org.example.Map.Characters;

import org.example.Map.Colideable;
import org.example.Map.GameMapCharacter;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class NPC extends GameMapCharacter implements Interactable, Colideable {

    public NPC(int width, int height, int x, int y, String[] sprites_path) {
        super(width, height, x, y, sprites_path);
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        System.out.println("Starting dialogue...");
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}
