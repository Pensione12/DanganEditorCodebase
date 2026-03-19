package org.example.Map.Characters;

public abstract class GameMapCharacter {

    private final int width;
    private final int height;

    protected int x,y;

    private String[] sprites;

    public GameMapCharacter(int width, int height, int x, int y, String[] sprites) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprites = sprites;
    }

    public void setPosition(int xpos, int ypos) {
        this.x = xpos;
        this.y = ypos;
    }
}
