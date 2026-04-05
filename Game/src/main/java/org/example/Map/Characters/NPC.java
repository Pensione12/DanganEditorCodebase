package org.example.Map.Characters;

import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;

import java.util.Map;

public class NPC extends GameMapCharacter implements Interactable, Colideable {

    public NPC(int width, int height, int x, int y, Map<SpriteStates, String> sprites) {
        super(width, height, x, y, sprites);
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        System.out.println("Starting dialogue...");
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }
}
