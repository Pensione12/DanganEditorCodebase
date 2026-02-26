package org.example.Map.Characters;

import org.example.Map.Colideable;
import org.example.Map.GameMapCharacter;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class Player extends GameMapCharacter implements Colideable {

    public Player(int width, int height, int x, int y, String[] sprites_path) {
        super(width, height, x, y, sprites_path);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}

