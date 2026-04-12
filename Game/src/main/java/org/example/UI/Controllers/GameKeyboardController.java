package org.example.UI.Controllers;

import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.World.GameWorld;


/**
 * Handles keyboard input during gameplay
 * This controller processes movement keys (W, A, S, D)
 * and interaction key (E), updating the player position
 * and triggering interactions with nearby objects
 */
public class GameKeyboardController implements EventHandler<KeyEvent> {

    private final GameWorld game;

    public GameKeyboardController(GameWorld game) {
        this.game = game;
    }

    /**
     * Handles key press events
     * Movement keys attempt to move if move is valid
     * The interaction key triggers interaction with nearby objects
     *
     * @param keyEvent trigged by user nput
     */
    @Override
    public void handle(KeyEvent keyEvent) {
        //example
//        Player player = game.getPlayer();
//        GameMap map = game.getCurrentMap();
//
//        switch (keyEvent.getCode()) {
//            case W -> {
//                boolean move = map.canMoveTo(player.getX(), player.getY() -0.5);
//                if(move) {
//                    player.setPosition(player.getX(), player.getY()-0.5);
//                    player.isStill = false;
//                }
//            }
//
//            case S -> {
//                boolean move = map.canMoveTo(player.getX(), player.getY()+0.5);
//                if(move) {
//                    player.setPosition(player.getX(), player.getY()+0.5);
//                    player.isStill = false;
//                }
//            }
//
//            case A -> {
//                boolean move = map.canMoveTo(player.getX() -0.5, player.getY());
//                if(move) {
//                    player.setPosition(player.getX() -0.5 , player.getY());
//                    player.isStill = false;
//                }
//            }
//
//            case D -> {
//                boolean move = map.canMoveTo(player.getX()+0.5, player.getY());
//                if(move) {
//                    player.setPosition(player.getX()+0.5, player.getY());
//                    player.isStill = false;
//                }
//            }
//
//            case E -> {
//                Interactable interactable = game.getInteractableAt(player.getX(), player.getY());
//                Interaction interaction = new Interaction(game.getPlayer(), game);
//                interaction.doInteraction(interactable);
//            }
//        }
    }
}
