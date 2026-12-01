package org.example.Map.Objects;

import org.example.Map.Colideable;

/**
 * Represents a wall on the map
 * Walls are obstacles that block player movement
 */
public class Wall extends GameMapObject implements Colideable {

    /**
     * Handles wall behavior.
     * @param width in pixels
     * @param height in pixels
     * @param x location on x axis
     * @param y on y axis
     */
    public Wall(double width, double height, double x, double y) {
        super(width, height, x, y);
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}