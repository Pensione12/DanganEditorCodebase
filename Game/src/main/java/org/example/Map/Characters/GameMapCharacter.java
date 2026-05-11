package org.example.Map.Characters;

import javafx.scene.image.Image;
import org.example.States.SpriteStates;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class for characters
 */
public abstract class GameMapCharacter {

    private final int width;
    private final int height;
    private String name;

    public boolean isStill = true;

    protected double x,y;

    private Map<SpriteStates, Image> sprites;
    private SpriteStates currentSprite = SpriteStates.STILL;

    private int animcount = 0;
    private boolean animflag = false;

    /**
     * Constuctor template for abstract class GameMap
     *
     * @param width character width
     * @param height character height
     * @param x characters position on x
     * @param y characters position on y
     * @param sprites dictionary containing path for sprite and its corresponding State
     *
     **/
    public GameMapCharacter(int width, int height, double x, double y, Map<SpriteStates, String> sprites, String name) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprites = loadSprites(sprites);
        this.name = name;
    }

    /**
     * Loads and creates images for this.sprites from dictionary of paths and spriteStates
     *
     * @param paths dictionary of paths to images and its corresponding state
     * @return loaded sprites, ready to be used
     */
    private Map<SpriteStates, Image> loadSprites(Map<SpriteStates, String> paths) {
        Map<SpriteStates, Image> load = new HashMap<>();

        for(var val : paths.entrySet()) {
            load.put(val.getKey(), new Image("file:"+val.getValue()));
        }

        return load;
    }

    public void setPosition(double xpos, double ypos) {
        this.x = xpos;
        this.y = ypos;
    }

    public String getName() {
        return name;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setState(SpriteStates state) {
        this.currentSprite = state;
    }

    public Image getCurrentSprite() {
        return sprites.get(currentSprite);
    }

    public Image getSprite(SpriteStates state) {
        if (state == null) {
            return getCurrentSprite();
        }

        Image sprite = sprites.get(state);

        if (sprite == null) {
            sprite = sprites.get(SpriteStates.STILL);
        }

        return sprite;
    }

    /**
     *  Updates currentsprite for walking or for standing still
     *  Sets currentsprite depending of IsStill and animflag
     *  if character is still, then SpriteStates.STILL is set
     *  otherwise:
     *  currentSprite = animFlag ? SpriteStates.WALK1 : SpriteStates.WALK2
     *
     *  animflag is updated once in 10 calls.
     *
     */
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