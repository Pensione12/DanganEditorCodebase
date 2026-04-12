package org.example.Map.Characters;

import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.States.SpriteStates;

import java.util.Map;

public class NPC extends GameMapCharacter implements Interactable, Colideable {

    /**
    * Constructor for NPC
    * @param width character width
    * @param height character height
    * @param x characters position on x
    * @param y characters position on y
    * @param sprites dictionary containing path for sprite and its corresponding State
    *
    */
    public NPC(int width, int height, int x, int y, Map<SpriteStates, String> sprites) {
        super(width, height, x, y, sprites);
    }

    /**
    * NPC implements interface {@link Interactable}, so we can interact with it
     */
    @Override
    public boolean canBeInteracted() {
        return true;
    }

    /**
    * NPC implements interface {@link Interactable}, so it has interaction
    *
    * Interaction with NPC starts dialogue
    *
    * @param interaction typeof Interaction
    * interaction connects player and model and allows us to call interact methods
    */
    @Override
    public void interact(Interaction interaction) {
    }

    /**
    * NPC implements interface {@link Colideable}, so it can block movement,
    */
    @Override
    public boolean blocksMovement() {
        return true;
    }
}
