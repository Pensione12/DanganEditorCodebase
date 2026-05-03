package org.example.Map.Characters;

import javafx.scene.image.Image;
import org.example.Map.Colideable;
import org.example.States.SpriteStates;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class for all characters on the map (player, NPC, etc.)
 * Handles position, size, and sprite states.
 */
public abstract class GameMapCharacter implements Colideable {

    protected int width;
    protected int height;

    protected double x;
    protected double y;

    protected Map<SpriteStates, Image> sprites = new HashMap<>();
    protected SpriteStates currentState = SpriteStates.STILL;

    public GameMapCharacter(int width, int height, double x, double y, Map<SpriteStates, String> spritePaths) {
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;

        loadSprites(spritePaths);
    }

    /**
     * Loads sprite images from given paths
     */
    private void loadSprites(Map<SpriteStates, String> spritePaths) {
        for (Map.Entry<SpriteStates, String> entry : spritePaths.entrySet()) {
            sprites.put(entry.getKey(), new Image(entry.getValue()));
        }
    }

    public Image getCurrentSprite() {
        return sprites.get(currentState);
    }

    public void setState(SpriteStates state) {
        this.currentState = state;
    }

    public SpriteStates getState() {
        return currentState;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}