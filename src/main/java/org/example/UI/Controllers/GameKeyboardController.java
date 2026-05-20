package org.example.UI.Controllers;


import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.Save.SaveManager;
import org.example.States.GameStates;
import org.example.States.TrialState;
import org.example.Trial.Choice;
import org.example.Trial.Evidence;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;
import org.example.utils.LoggerController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles keyboard input during gameplay
 * This controller processes movement keys (W, A, S, D)
 * and interaction key (E), updating the player position
 * and triggering interactions with nearby objects
 * T for test class trial
 * U for load last save
 * L for switching toggle logs
 */
public class GameKeyboardController implements EventHandler<KeyEvent> {
    private static final Logger LOG = LoggerFactory.getLogger(GameKeyboardController.class);

    private final GameWorld game;

    public GameKeyboardController(GameWorld game) {
        this.game = game;
    }

    /**
     * Handles key press events
     * Depending of current active modes different
     * controls are made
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

    /**
     * Handles keyboard input while its map mode
     * Movement keys attempt to move the player after collision checks.
     * The interaction key triggers the closest interactable object.
     * Other keys handle inventory, loading, logger toggling, and trial start.
     *
     * @param keyEvent key event to process
     */
    private void handleMapInput(KeyEvent keyEvent) {
        Player player = game.getPlayer();
        GameMap map = game.getCurrentMap();

        if (player == null || map == null) {
            return;
        }

        LOG.info("INFO: Pressed...{}", keyEvent.getCode());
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
                if (game.getEvidenceManager().getEvidenceById("correct") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "correct",
                            "Correct evidence",
                            "Correct bullet",
                            false
                    ));
                }

                if (game.getEvidenceManager().getEvidenceById("false1") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "false1",
                            "false evidence 1",
                            "false info",
                            false
                    ));
                }

                if (game.getEvidenceManager().getEvidenceById("false2") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "false2",
                            "false evidence 2",
                            "false info 2",
                            false
                    ));
                }

                game.getTrialManager().initTrial(
                        game.getStoryManager().getTrialPath(),
                        game.getDialogueManager(),
                        game.getEvidenceManager()
                );
            }
            case TAB -> game.toggleInventory();
            case U -> SaveManager.load(game);
            case L -> LoggerController.toggle();
        }
    }


    /**
     * Handles keyboard input during trial.
     * This method supports trial dialogue progression,
     * nonstop debate controls,
     * truth bullet selection/shooting
     * and choice selection.
     *
     * @param keyEvent key event to process
     */
    private void handleTrialInput(KeyEvent keyEvent) {

        if (game.getDialogueManager().isActive()) {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                game.getDialogueManager().nextLine();
                game.getTrialManager().advanceAfterDialogue(game.getDialogueManager());
                handleTrialFinished();
            }
            return;
        }

        if (game.getTrialManager().getCurrentState() == TrialState.NONSTOP_DEBATE) {
            switch (keyEvent.getCode()) {
                case ENTER -> game.getTrialManager().nextDebateStatement();
                case TAB -> game.getTrialManager().selectNextTruthBullet();
                case SPACE -> {
                    if (TrialHUDRenderer.isBulletShotActive() || TrialHUDRenderer.isCorrectHitActive()) {
                        return;
                    }

                    boolean hitStatement = TrialHUDRenderer.isCursorOnCurrentStatement();
                    boolean correct = game.getTrialManager().shootCurrentStatement(hitStatement);

                    TrialHUDRenderer.startBulletShot(correct);

                    if (correct) {
                        TrialHUDRenderer.startCorrectHitSequence();
                        game.getTrialManager().heal(1);
                    } else {
                        game.getTrialManager().damage(1);
                    }
                }
            }
        }

        if (game.getTrialManager().getCurrentState() == TrialState.CHOICE) {
            switch (keyEvent.getCode()) {
                case W -> game.getTrialManager().moveChoiceUp();
                case S -> game.getTrialManager().moveChoiceDown();

                case ENTER -> {
                    Choice choice = game.getTrialManager().confirmChoice();

                    if (choice != null && choice.isCorrect()) {
                        game.getTrialManager().heal(1);
                        game.getTrialManager().continueAfterMinigame(
                                game.getDialogueManager());
                    } else if (choice != null) {
                        game.getTrialManager().damage(1);
                        game.getDialogueManager().startDialogue(choice.getWrong_dialogue());
                    }
                }
            }
        }
    }

    /**
     * Checks whether the active trial has ended and, if so, advances the story.
     * When a trial is no longer active, this method moves the story to the next
     * chapter/day, reloads the new day maps, and returns the game to daily life mode.
     * This method is called right after class trial end of steps.
     */
    private void handleTrialFinished() {
        if (game.getTrialManager().isActive()) {
            return;
        }

        game.getStoryManager().advanceAfterTrial();
        GameWorldLoader.loadDay(game);
        game.setCurrent_phaze(GameStates.DAILYLIFE);
    }
}

