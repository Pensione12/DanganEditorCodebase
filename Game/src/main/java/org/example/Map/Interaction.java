package org.example.Map;

import org.example.Map.Characters.Player;
import org.example.Map.Objects.Door;
import org.example.World.GameWorld;

//changed to record
public record Interaction(Player player, GameWorld world) {

    //will be "bridge" between world and objects for interaction

    public void doInteraction(Interactable obj) {
        Interactable object = world.getInteractableAt(player.getX(), player.getY());
    }
}
