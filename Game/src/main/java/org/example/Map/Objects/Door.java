package org.example.Map.Objects;

import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

public class Door extends GameMapObject implements Interactable, Colideable {

    private final String targetmapID;
    private final int targetXpos;
    private final int targetYpos;

    public Door(double width, double height, int x, int y,
                String targetmapID, int targetXpos, int targetYpos) {
        super(width, height, x, y);
        this.targetmapID = targetmapID;
        this.targetYpos = targetYpos;
        this.targetXpos = targetXpos;
    }

    public int getTargetXpos() {
        return targetXpos;
    }

    public String getTargetmapID() {
        return targetmapID;
    }

    public int getTargetYpos() {
        return targetYpos;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        if(interaction == null) {
            return;
        }
        interaction.world().changeMap(targetmapID, targetXpos, targetYpos);
        System.out.println("im interacting...sending on diff level...");
    }
}
