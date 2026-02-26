package org.example.Map;

public abstract class GameMapCharacter {

    private final int width;
    private final int height;

    protected int x, y;

    private String[] sprites;

    public GameMapCharacter(int width, int height, int x, int y, String[] sprites) {
        this.width = width;
        this.x = x;
        this.height = height;
        this.y = y;
        this.sprites = sprites;
    }

    public void setPosition(int xpos, int ypos) {
        this.x = xpos;
        this.y = ypos;
    }
}
