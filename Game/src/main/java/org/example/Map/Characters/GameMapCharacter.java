package org.example.Map.Characters;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;
import java.util.SimpleTimeZone;

public abstract class GameMapCharacter {

    private final int width;
    private final int height;

    public boolean isStill = true;

    protected int x,y;

    private Map<SpriteStates, Image> sprites;
    private SpriteStates currentSprite = SpriteStates.STILL;

    private int animcount = 0;
    private boolean animflag = false;

    public GameMapCharacter(int width, int height, int x, int y, Map<SpriteStates, String> sprites) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprites = loadSprites(sprites);
    }

    private Map<SpriteStates, Image> loadSprites(Map<SpriteStates, String> paths) {
        Map<SpriteStates, Image> load = new HashMap<>();

        for(var val : paths.entrySet()) {
            load.put(val.getKey(), new Image("file:"+val.getValue()));
        }

        return load;

    }

    public void setPosition(int xpos, int ypos) {
        this.x = xpos;
        this.y = ypos;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setState(SpriteStates state) {
        this.currentSprite = state;
    }

    public Image getCurrentSprite() {
        return sprites.get(currentSprite);
    }

    public void animupdate() {
        if(isStill) {
            setState(SpriteStates.STILL);
            return;
        }

        animcount++;

        if(animcount >= 10) {
            animcount = 0;
            animflag = !animflag;
        }
        currentSprite = animflag ? SpriteStates.WALK1 : SpriteStates.WALK2;
    }
}
