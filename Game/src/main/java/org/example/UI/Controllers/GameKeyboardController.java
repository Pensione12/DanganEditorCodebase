package org.example.UI.Controllers;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.States.TrialState;
import org.example.Trial.Evidence;
import org.example.Trial.TrialManager;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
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

        if (game.getTrialManager().isActive()) {
            handleTrialInput(keyEvent);
            return;
        }

        if (game.getDialogueManager().isActive()) {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                game.getDialogueManager().nextLine();
            }
            return;
        }

        handleMapInput(keyEvent);
    }

    private void handleMapInput(KeyEvent keyEvent) {
        Player player = game.getPlayer();
        GameMap map = game.getCurrentMap();

        if (player == null || map == null) {
            return;
        }

        switch (keyEvent.getCode()) {
            case W -> {
                boolean move = map.canMoveTo(player.getX(), player.getY() - 0.5);
                if (move) {
                    player.setPosition(player.getX(), player.getY() - 0.5);
                    player.isStill = false;
                }
            }
            case S -> {
                boolean move = map.canMoveTo(player.getX(), player.getY() + 0.5);
                if (move) {
                    player.setPosition(player.getX(), player.getY() + 0.5);
                    player.isStill = false;
                }
            }
            case A -> {
                boolean move = map.canMoveTo(player.getX() - 0.5, player.getY());
                if (move) {
                    player.setPosition(player.getX() - 0.5, player.getY());
                    player.isStill = false;
                }
            }
            case D -> {
                boolean move = map.canMoveTo(player.getX() + 0.5, player.getY());
                if (move) {
                    player.setPosition(player.getX() + 0.5, player.getY());
                    player.isStill = false;
                }
            }
            case E -> {
                Interactable interactable = game.getInteractableAt(
                        player.getX(),
                        player.getY()
                );

                Interaction interaction = new Interaction(game.getPlayer(), game);
                interaction.doInteraction(interactable);
            }
            case T -> {
                if (game.getEvidenceManager().getEvidenceById("door_record") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "door_record",
                            "Door oppened",
                            "A record showing the door could not have been locked the whole time.",
                            false
                    ));
                }

                if (game.getEvidenceManager().getEvidenceById("not_door") == null) {

                    game.getEvidenceManager().addEvidence(new Evidence(
                            "not_door",
                            "Missing key",
                            "Victim didnt have their key on them",
                            false
                    ));
                }

                game.getTrialManager().initTrial(
                        "C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\Story\\PROLOGUE\\Trial\\trial1.json",
                        game.getDialogueManager(),
                        game.getEvidenceManager()
                );
            }

            case TAB -> {
                game.toggleInventory();
            }
        }
    }

    private void handleTrialInput(KeyEvent keyEvent) {

        if (game.getDialogueManager().isActive()) {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                game.getDialogueManager().nextLine();
                game.getTrialManager().advanceAfterDialogue(game.getDialogueManager());
            }
            return;
        }

        if (game.getTrialManager().getCurrentState() == TrialState.NONSTOP_DEBATE) {
            switch (keyEvent.getCode()) {
                case ENTER -> game.getTrialManager().nextDebateStatement();
                case TAB -> game.getTrialManager().selectNextTruthBullet();
                case SPACE -> {
                    boolean hitStatement = TrialHUDRenderer.isCursorOnCurrentStatement();
                    boolean correct = game.getTrialManager().shootCurrentStatement(
                            game.getDialogueManager(),
                            hitStatement
                    );

                    if (correct) {
                        TrialHUDRenderer.startCorrectHitSequence();
                    }
                }
            }
        }
    }
}

