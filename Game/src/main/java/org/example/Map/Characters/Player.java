package org.example.Map.Characters;

import org.example.States.SpriteStates;

import java.util.Map;

public class Player extends GameMapCharacter {

    /**
     * Constructor for NPC
     * @param width character width
     * @param height character height
     * @param x characters position on x
     * @param y characters position on y
     * @param sprites dictionary containing path for sprite and its corresponding State
     */
    public Player(int width, int height, double x, double y, Map<SpriteStates, String> sprites_path) {
        super(width, height, x, y, sprites_path);
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }
}


