package org.example.UI.Controllers;

import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.example.utils.SoundEffects;
import org.example.UI.View.Renderers.HUD.Records.RebuttalBladeStroke;
import org.example.utils.VideoPlayer;
import org.example.Trial.TrialManager;
import org.example.UI.View.Renderers.HUD.TruthBulletEffects;
import org.example.UI.View.GameViewport;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.Save.SaveManager;
import org.example.States.TrialState;
import org.example.Trial.Choice;
import org.example.Trial.NonStopDebate;
import org.example.UI.View.Renderers.HUD.InventoryHUDRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.UI.View.Renderers.HUD.SlashRebuttalRenderer;
import org.example.UI.View.Renderers.HUD.RebuttalBlade;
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
    private final InventoryHUDRenderer inventory;
    private RebuttalBladeStroke rebuttalBlade;
    private final SoundEffects effects = new SoundEffects();
    private final VideoPlayer video = VideoPlayer.getInstance();
    private final PauseTransition impact = new PauseTransition(Duration.millis(TruthBulletEffects.TRAVEL_MILLIS));
    public GameKeyboardController(GameWorld game, InventoryHUDRenderer inventory) {
        this.game = game;
        this.inventory = inventory;
        game.getDialogueManager().setEndVideoHandler((path, after) -> video.play(path, () -> {
            after.run();
            advanceTrialAfterDialogue();
        }));
        effects.preloadAll();
    }

    private final java.util.EnumSet<KeyCode> held = java.util.EnumSet.noneOf(KeyCode.class);

    public void release(KeyCode key) { held.remove(key); }
    public void clearKeys() { held.clear(); }

    public void advanceDialogue() {
        var dialogue = game.getDialogueManager();
        dialogue.confirm(System.nanoTime());
        advanceTrialAfterDialogue();
    }

    private void advanceTrialAfterDialogue() {
        var dialogue = game.getDialogueManager();
        if (!video.isActive() && game.getTrialManager().isActive()) {
            game.getTrialManager().advanceAfterDialogue(dialogue);
            handleTrialFinished();
        }
    }

    public void updateRebuttalBlade(GameViewport view, Point2D pointer) {
        var trial = game.getTrialManager();
        var round = trial.getActiveRebuttal();
        boolean aiming = pointer != null && round != null && round.getInterlude() == null
                && !round.isFinished() && !trial.isCaseFileOpen() && !trial.hasFailed();
        rebuttalBlade = aiming ? RebuttalBlade.stroke(view, pointer) : null;
        SlashRebuttalRenderer.setBlade(rebuttalBlade);
    }

    public void slash(boolean evidence) {
        var trial = game.getTrialManager();
        var rebuttal = trial.getActiveRebuttal();
        long now = System.nanoTime();
        if (rebuttalBlade == null || rebuttal == null || rebuttal.getInterlude() != null || rebuttal.isFinished()
                || trial.isCaseFileOpen() || trial.hasFailed()
                || SlashRebuttalRenderer.isStrikeAnimating(rebuttal, now)) {
            return;
        }
        var hit = SlashRebuttalRenderer.hit(rebuttal, rebuttalBlade);
        var result = trial.slashRebuttal(hit.section(), hit.target(), evidence);
        SlashRebuttalRenderer.showStrike(rebuttal, rebuttalBlade.from(), rebuttalBlade.to(), result, now);
        switch (result) {
            case MISS -> effects.play("switching.wav", .35);
            case PARTIAL, CUT -> effects.play("hit1.wav", .6);
            case DEFLECTED -> effects.play("wronghit.wav", .55);
            case SUCCESS -> effects.play("hit2.wav", .7);
        }
    }

    public void confirmRebuttalInterlude() {
        var trial = game.getTrialManager();
        var round = trial.getActiveRebuttal();
        long now = System.nanoTime();
        if (round != null && round.getInterlude() != null && !trial.hasFailed()
                && !SlashRebuttalRenderer.isStrikeAnimating(round, now)
                && SlashRebuttalRenderer.advanceReply(round, now)) {
            round.continueRound();
            SlashRebuttalRenderer.hide();
        }
    }

    public void finishTrialMinigame() {
        game.getTrialManager().continueAfterMinigame(game.getDialogueManager());
        handleTrialFinished();
    }

    public void stopEffects() {
        impact.stop();
        effects.stop();
    }

    /**
     * Handles key press events
     * Depending of current active modes different
     * controls are made
     * @param keyEvent trigged by user nput
     */
    @Override
    public void handle(KeyEvent keyEvent) {
        boolean firstPress = held.add(keyEvent.getCode());
        var dialogue = game.getDialogueManager();
        boolean trialActive = game.getTrialManager().isActive();
        if (game.isInventoryOpen() && !dialogue.isActive() && !trialActive) {
            handleInventoryInput(keyEvent, firstPress);
            return;
        }
        if (!firstPress) {
            keyEvent.consume();
            return;
        }
        if (dialogue.isActive()) {
            switch (keyEvent.getCode()) {
                case F -> dialogue.toggleAuto();
                case SPACE, ENTER -> advanceDialogue();
                default -> { }
            }
            keyEvent.consume();
            return;
        }
        if (trialActive) {
            handleTrialInput(keyEvent);
            return;
        }

        handleMapInput(keyEvent);
    }

    private void handleInventoryInput(KeyEvent event, boolean firstPress) {
        var items = game.getPlayer().getInventory();
        switch (event.getCode()) {
            case TAB, ESCAPE -> {
                if (firstPress) game.toggleInventory();
            }
            case LEFT, A -> inventory.move(items, -1, 0);
            case RIGHT, D -> inventory.move(items, 1, 0);
            case UP, W -> inventory.move(items, 0, -1);
            case DOWN, S -> inventory.move(items, 0, 1);
            case PAGE_UP -> inventory.scrollDescription(-1);
            case PAGE_DOWN -> inventory.scrollDescription(1);
        }
        event.consume();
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
        GameMap map = game.getCurrentMap();

        if (game.getPlayer() == null || map == null) {
            return;
        }

        LOG.info("INFO: Pressed...{}", keyEvent.getCode());
        switch (keyEvent.getCode()) {
            case E -> {
                Interactable interactable = game.getInteractableAt(
                        game.getPlayer().getX(),
                        game.getPlayer().getY()
                );

                Interaction interaction = new Interaction(game.getPlayer(), game);
                interaction.doInteraction(interactable);
            }
            case T -> game.getTrialManager().initTrial(
                    game.getStoryManager().getTrialPath(),
                    game.getDialogueManager(),
                    game.getEvidenceManager()
            );
            case TAB -> handleInventoryInput(keyEvent, true);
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
        var trial = game.getTrialManager();
        if (trial.hasFailed()) {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                trial.retry(game.getDialogueManager());
            } else if (keyEvent.getCode() == KeyCode.ESCAPE) {
                game.getDialogueManager().endDialogue();
                trial.endTrial();
            }
            return;
        }
        if (trial.isCaseFileOpen()) {
            switch (keyEvent.getCode()) {
                case LEFT, UP, W, A -> {
                    trial.moveEvidenceSelection(-1);
                    effects.play("switching.wav", 0.5);
                }
                case RIGHT, DOWN, S, D, TAB -> {
                    trial.moveEvidenceSelection(1);
                    effects.play("switching.wav", 0.5);
                }
                case ENTER -> trial.confirmCaseFile();
                case ESCAPE -> trial.setCaseFileOpen(false);
            }
            keyEvent.consume();
            return;
        }

        if (trial.getCurrentState() == TrialState.REBUTTAL) {
            var round = trial.getActiveRebuttal();
            if (round != null && round.getInterlude() != null) {
                if (keyEvent.getCode() == KeyCode.ENTER) confirmRebuttalInterlude();
            } else if (round != null && !round.isFinished()) {
                switch (keyEvent.getCode()) {
                    case E -> {
                        trial.setCaseFileOpen(true);
                        if (trial.isCaseFileOpen()) SlashRebuttalRenderer.hide();
                    }
                    case TAB -> {
                        trial.selectNextTruthBullet();
                        effects.play("bulletswitch.wav", .45);
                    }
                    case SPACE -> slash(keyEvent.isShiftDown());
                    default -> { }
                }
            }
            keyEvent.consume();
            return;
        }

        if (game.getTrialManager().getCurrentState() == TrialState.NONSTOP_DEBATE) {
            TrialState state = TrialState.NONSTOP_DEBATE;
            switch (keyEvent.getCode()) {
                case TAB -> {
                    effects.play("bulletswitch.wav", 0.45);
                    game.getTrialManager().selectNextTruthBullet();
                }
                case E -> {
                    if (!TrialHUDRenderer.isBulletShotActive() && !TrialHUDRenderer.isCorrectHitActive()) {
                        trial.setCaseFileOpen(true);
                    }
                }
                case SPACE -> {
                    var debate = game.getTrialManager().getActiveDebate();
                    if (debate == null || debate.getCurrentStatement() == null || !TrialHUDRenderer.hasAimPosition()
                            || TrialHUDRenderer.isBulletShotActive() || TrialHUDRenderer.isCorrectHitActive()) {
                        return;
                    }

                    effects.play("shot.wav", 0.5);
                    var statement = debate.getCurrentStatement();
                    boolean hitWeakPoint = TrialHUDRenderer.isCursorOnCurrentStatement(statement);
                    boolean hitText = TrialHUDRenderer.isCursorOnDebateText(statement);
                    var result = trial.shootCurrentStatement(hitText, hitWeakPoint);
                    boolean collided = result != TrialManager.ShotResult.MISSED;

                    boolean correct;
                    switch (result) {
                        case CORRECT -> {
                            correct = true;
                            impact.setOnFinished(event -> effects.play("hit2.wav", .5));
                            impact.playFromStart();
                        }
                        case WRONG_EVIDENCE, HIT_TEXT -> {
                            correct = false;
                            impact.setOnFinished(event -> effects.play("wronghit.wav", .5));
                            impact.playFromStart();
                            effects.play("hit1.wav", 0.5);
                        }
                        default -> correct = false;
                    }

                    TrialHUDRenderer.startBulletShot(correct, collided);

                    if (correct) {
                        TrialHUDRenderer.startCorrectHitSequence(() -> {
                            effects.play("thatswrongsup.wav", 0.6);
                            effects.play("thatswrong.wav", 1);
                        });
                        game.getTrialManager().heal(1);
                    } else if (collided) {
                        game.getTrialManager().damage(1);
                    }
                }
            }
        }

        if (game.getTrialManager().getCurrentState() == TrialState.CLOSING_ARGUMENT) {
            switch (keyEvent.getCode()) {
                case LEFT, A, UP, W -> game.getTrialManager().movePanel(-1);
                case RIGHT, D, DOWN, S -> game.getTrialManager().movePanel(1);
                case ENTER -> {
                    game.getTrialManager().confirmPanel(game.getDialogueManager());
                    handleTrialFinished();
                }
            }
            return;
        }

        if (game.getTrialManager().getCurrentState() == TrialState.CHOICE) {
            switch (keyEvent.getCode()) {
                case W, UP -> game.getTrialManager().moveChoiceUp();
                case S, DOWN -> game.getTrialManager().moveChoiceDown();

                case ENTER -> {
                    Choice choice = game.getTrialManager().confirmChoice();

                    if (choice != null && choice.isCorrect()) {
                        game.getTrialManager().heal(1);
                        finishTrialMinigame();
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
        game.setCurrent_phaze(game.getStoryManager().getDayPhase());
        GameWorldLoader.enterDay(game);
    }

}
