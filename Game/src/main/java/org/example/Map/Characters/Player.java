package org.example.Map.Characters;

import org.example.Map.Colideable;
import org.example.Map.GameMapCharacter;
import org.example.Map.Interactable;

public class Player extends GameMapCharacter implements Interactable, Colideable {

    public Player(int width, int height, int x, int y, String[] sprites_path) {
        super(width, height, x, y, sprites_path);
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact() {
        System.out.println("Starting dialogue...");
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}

