package org.example.UI.Controllers;


import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.example.utils.SoundEffects;
import org.example.Trial.TrialManager;
import org.example.UI.View.Renderers.HUD.TruthBulletEffects;
import org.example.UI.View.GameViewport;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.Save.SaveManager;
import org.example.States.GameStates;
import org.example.States.TrialState;
import org.example.Trial.Choice;
import org.example.Trial.Evidence;
import org.example.Trial.NonStopDebate;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.UI.View.Renderers.HUD.SlashRebuttalRenderer;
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
    private Point2D rebuttalPointer;
    private final SoundEffects effects = new SoundEffects();
    private final PauseTransition impact = new PauseTransition(Duration.millis(TruthBulletEffects.TRAVEL_MILLIS));
    public GameKeyboardController(GameWorld game) {
        this.game = game;
        effects.preloadAll();
    }

    private final java.util.EnumSet<KeyCode> held = java.util.EnumSet.noneOf(KeyCode.class);

    public void release(KeyCode key) { held.remove(key); }
    public void clearKeys() { held.clear(); }

    public void advanceDialogue() {
        var dialogue = game.getDialogueManager();
        dialogue.confirm(System.nanoTime());
        if (game.getTrialManager().isActive()) {
            game.getTrialManager().advanceAfterDialogue(dialogue);
            handleTrialFinished();
        }
    }

    public void setRebuttalPointer(Point2D pointer) {
        rebuttalPointer = pointer;
    }

    private static Point2D slashRadius(Point2D pointer) {
        double x = pointer.getX() - GameViewport.BASE_WIDTH / 2.0;
        double y = pointer.getY() - GameViewport.BASE_HEIGHT / 2.0;
        double octant = Math.PI / 4;
        double angle = Math.round(Math.atan2(y, x) / octant) * octant;
        return new Point2D(68 * Math.cos(angle), 68 * Math.sin(angle));
    }

    public void slash(boolean evidence) {
        var trial = game.getTrialManager();
        var rebuttal = trial.getActiveRebuttal();
        long now = System.nanoTime();
        if (rebuttalPointer == null || rebuttal == null || rebuttal.getInterlude() != null || rebuttal.isFinished()
                || trial.isCaseFileOpen() || trial.hasFailed()
                || SlashRebuttalRenderer.isStrikeAnimating(rebuttal, now)) {
            return;
        }
        Point2D radius = slashRadius(rebuttalPointer);
        Point2D from = rebuttalPointer.subtract(radius);
        Point2D to = rebuttalPointer.add(radius);
        var hit = SlashRebuttalRenderer.hit(rebuttal, from, to);
        var result = trial.slashRebuttal(hit.section(), hit.target(), evidence);
        SlashRebuttalRenderer.showStrike(rebuttal, from, to, result, now);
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
        if (round != null && round.getInterlude() != null && !trial.hasFailed()
                && !SlashRebuttalRenderer.isStrikeAnimating(round, System.nanoTime())) {
            round.continueRound();
            SlashRebuttalRenderer.hide();
        }
    }

    public void finishRebuttal() {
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
        if (!held.add(keyEvent.getCode())) {
            keyEvent.consume();
            return;
        }
        var dialogue = game.getDialogueManager();
        if (dialogue.isActive()) {
            switch (keyEvent.getCode()) {
                case L -> dialogue.toggleJournal();
                case F -> { if (!dialogue.isJournalOpen()) dialogue.toggleAuto(); }
                case UP -> { if (dialogue.isJournalOpen()) dialogue.scrollJournal(-1); }
                case DOWN, SPACE, ENTER -> {
                    if (dialogue.isJournalOpen()) dialogue.scrollJournal(1);
                    else if (keyEvent.getCode() != KeyCode.DOWN) advanceDialogue();
                }
                case ESCAPE -> { if (dialogue.isJournalOpen()) dialogue.toggleJournal(); }
                default -> { }
            }
            keyEvent.consume();
            return;
        }
        if (game.getTrialManager().isActive()) {
            handleTrialInput(keyEvent);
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
            case T -> {
                if (game.getEvidenceManager().getEvidenceById("marks") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "marks",
                            "Кровавый топор",
                            "Топор найден в туалете, на нём окрв.отпечатки Нэкомару",
                            false, "/GameAssets/Trial/fireaxe.png"
                    ));
                }

                if (game.getEvidenceManager().getEvidenceById("nagito") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "nagito",
                            "Смазанные отпечатки",
                            "Кто-то скрыл следы",
                            false, "/GameAssets/Trial/misleading.png"
                    ));
                }

                if (game.getEvidenceManager().getEvidenceById("correct") == null) {
                    game.getEvidenceManager().addEvidence(new Evidence(
                            "correct",
                            "Показания Каэде",
                            "Каэде видела как они шли в сад",
                            false, "/GameAssets/Trial/nagitonekomaru.png"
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

