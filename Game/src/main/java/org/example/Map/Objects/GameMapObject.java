package org.example.Map.Objects;

public abstract class GameMapObject {
    private final double width;
    private final double height;

    protected int x,y;

    public GameMapObject(double width, double height, int x, int y) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int xpos, int ypos) {
        this.x = xpos;
        this.y = ypos;
    }

    public boolean blocksMovement() {
        return false;
    }
}
