package org.example.Map.Characters;

import javafx.scene.image.Image;
import org.example.Map.GameMap;
import org.example.States.SpriteStates;

import java.util.Map;

/**
 * Base class for characters
 */
public abstract class GameMapCharacter extends GameMap {

    private final int width;
    private final int height;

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
    public GameMapCharacter(int width, int height, double x, double y, Map<SpriteStates, String> sprites) {
    }

    /**
    * Loads and creates images for this.sprites from dictionary of paths and spriteStates
    *
    * @param paths dictionary of paths to images and its corresponding state
    * @return loaded sprites, ready to be used
    */
    private Map<SpriteStates, Image> loadSprites(Map<SpriteStates, String> paths) {
        return null;
    }

    public void setPosition(double xpos, double ypos) {
        this.x = xpos;
        this.y = ypos;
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
    }
}
