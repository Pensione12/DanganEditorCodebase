package org.example.Map;

public abstract class GameMapObject {
    private final int width;
    private final int height;

    protected int x, y;

    private String imgFileName;

    public GameMapObject(int width, int height, int x, int y, String imgFileName) {
        this.width = width;
        this.x = x;
        this.height = height;
        this.y = y;
        this.imgFileName = imgFileName;
    }

    public boolean blocksMovement() {
        return false;
    }
}
