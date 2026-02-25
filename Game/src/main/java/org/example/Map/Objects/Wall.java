package org.example.Map.Objects;

import org.example.Map.Colideable;
import org.example.Map.GameMapObject;

public class Wall extends GameMapObject implements Colideable {

    public Wall(int width, int height, int x, int y, String imgFileName) {
        super(width, height, x, y, imgFileName);
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }

}
