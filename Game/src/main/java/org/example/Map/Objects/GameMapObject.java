package org.example.Map.Objects;

import org.example.Map.GameMap;

/**
 * Base class for representing all objects placed on the game map
 * Subclasses define specific behavior for example collision or interaction
 */
public abstract class GameMapObject {
    private final double width;
    private final double height;

    protected double x,y;

    /**
     * Constuctor
     *
     * @param width width of object
     * @param height height of object
     * @param x object position on x
     * @param y object position on y
     */

    public GameMapObject(double width, double height, double x, double y) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setPosition(double xpos, double ypos) {
        this.x = xpos;
        this.y = ypos;
    }

    /**
     * Originally all objects dont have colision.
     * It changes if object implements {@link org.example.Map.Colideable}
     */
    public boolean blocksMovement() {
        return false;
    }

    public double getWidth() {
        return this.width;
    }

    public double getHeight() {
        return this.height;
    }
}


