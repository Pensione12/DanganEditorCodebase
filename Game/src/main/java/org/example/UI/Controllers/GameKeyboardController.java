package org.example.UI.Controllers;

import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;
import org.example.Map.Characters.Player;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.World.GameWorld;

public class GameKeyboardController implements EventHandler<KeyEvent> {

    private final GameWorld game;

    public GameKeyboardController(GameWorld game) {
        this.game = game;
    }

    @Override
    public void handle(KeyEvent keyEvent) {
        Player player = game.getPlayer();

        switch (keyEvent.getCode()) {
            case W -> {
                player.setPosition(player.getX(), player.getY()-1);
                player.isStill = false;
            }

            case S -> {
                player.setPosition(player.getX(), player.getY()+1);
                player.isStill = false;
            }

            case A -> {
                player.setPosition(player.getX() - 1, player.getY());
                player.isStill = false;
            }

            case D -> {
                player.setPosition(player.getX() + 1, player.getY());
                player.isStill = false;
            }

            case E -> {
                Interactable interactable = game.getInteractableAt(player.getX(), player.getY());
                Interaction interaction = new Interaction(game.getPlayer(), game);
                interaction.doInteraction(interactable);
            }
        }
    }
}
