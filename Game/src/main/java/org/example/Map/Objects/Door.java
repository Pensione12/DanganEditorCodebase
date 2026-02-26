package org.example.Map.Objects;

import org.example.Map.Colideable;
import org.example.Map.GameMapObject;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class Door extends GameMapObject implements Interactable, Colideable {

    private final String targetmapID;
    private int targetXpos;
    private int targetYpos;

    public Door(int width, int height, int x, int y, String imgFileName,
                String targetmapID, int targetXPpos, int targetYpos) {
        super(width, height, x, y, imgFileName);
        this.targetmapID = targetmapID;
        this.targetYpos = targetYpos;
        this.targetXpos = targetXPpos;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        interaction.getWorld().changeMap(targetmapID, targetXpos, targetYpos);
        System.out.println("im interacting...sending on diff level...");
    }
}
