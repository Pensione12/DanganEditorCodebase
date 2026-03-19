package org.example.Map.Objects;

import org.example.Map.Colideable;

public class Wall extends GameMapObject implements Colideable {

    public Wall(double width, double height, int x, int y) {
        super(width, height, x, y);
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }

}
