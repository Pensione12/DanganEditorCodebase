package org.example.Map;

import org.example.Map.Characters.Player;
import org.example.World.GameWorld;

public class Interaction {

    //will be "bridge" between world and objects for interaction

    private final Player player;
    private final GameWorld world;

    public Interaction(Player player, GameWorld world) {
        this.player = player;
        this.world = world;
    }

    public GameWorld getWorld() {
        return this.world;
    }

    public Player getPlayer() {
        return this.player;
    }

    public void doInteraction() {
        Interactable object = world.getInteractableAt(player.getX(), player.getY());
        if(object != null) {
            object.interact(this);
        }
    }
}
