package org.example.Map.Objects;

import org.example.Map.Colideable;

/**
 * Represents a wall on the map
 * Walls are obstacles that block player movement
 */
public class Wall extends GameMapObject implements Colideable {

    public Wall(double width, double height, int x, int y) {
        super(width, height, x, y);
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}
