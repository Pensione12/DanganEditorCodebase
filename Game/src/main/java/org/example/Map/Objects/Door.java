package org.example.Map.Objects;

import org.example.Map.Colideable;
import org.example.Map.GameMapObject;
import org.example.Map.Interactable;

public class Door extends GameMapObject implements Interactable, Colideable {

    private String targetmapID;
    private int targetXPpos;
    private int targetYpos;

    public Door(int width, int height, int x, int y, String imgFileName) {
        super(width, height, x, y, imgFileName);
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact() {
        System.out.println("im interacting...sending on diff level...");
    }
}
