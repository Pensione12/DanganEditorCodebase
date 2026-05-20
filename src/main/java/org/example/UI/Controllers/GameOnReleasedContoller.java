package org.example.UI.Controllers;

import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;
import org.example.World.GameWorld;
/**
 * Handles key release events
 * Used to reset player movement state when no keys are pressed
 */
public class GameOnReleasedContoller implements EventHandler<KeyEvent> {

    private final GameWorld world;

    public GameOnReleasedContoller(GameWorld world) {
        this.world = world;
    }

    /**
     * Resets player pos, by stopping him when he walks
     * to change animation
     */
    @Override
    public void handle(KeyEvent event) {
        if (world.getPlayer() != null) {
            world.getPlayer().isStill = true;
        }
    }
}
