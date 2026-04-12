package org.example.Map;

import org.example.Map.Characters.Player;
import org.example.Map.Objects.Door;
import org.example.World.GameWorld;

/**
 * Represents interaction context between the player and the world
 * Acts as a bridge between the interacting player and map objects
 */
public record Interaction(Player player, GameWorld world){

    /**
     * Does interaction with the given object
     *
     * @param obj object to interact with
     */
    public void doInteraction(Interactable obj) {
        //example
//        if(obj == null) {
//            return;
//        }
//        obj.interact(this);
    }
}
