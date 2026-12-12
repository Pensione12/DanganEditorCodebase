package org.example.UI.Controllers;

import javafx.animation.PauseTransition;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.util.Duration;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.Save.SaveManager;
import org.example.States.TrialState;
import org.example.Trial.Choice;
import org.example.Trial.TrialManager;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.CaseFileRenderer;
import org.example.UI.View.Renderers.HUD.DialogueChoiceRenderer;
import org.example.UI.View.Renderers.HUD.HandbookRenderer;
import org.example.UI.View.Renderers.HUD.InventoryHUDRenderer;
import org.example.UI.View.Renderers.HUD.RebuttalBlade;
import org.example.UI.View.Renderers.HUD.Records.DaytimeHudState;
import org.example.UI.View.Renderers.HUD.Records.InventoryLayout;
import org.example.UI.View.Renderers.HUD.Records.RebuttalBladeStroke;
import org.example.UI.View.Renderers.HUD.SlashRebuttalRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.UI.View.Renderers.HUD.TruthBulletEffects;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;
import org.example.utils.GameMusic;
import org.example.utils.LoggerController;
import org.example.utils.SoundEffects;
import org.example.utils.VideoPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;

/** Handles gameplay input and updates the current session each frame. */
public class GameKeyboardController implements EventHandler<KeyEvent> {
    private static final Logger LOG = LoggerFactory.getLogger(GameKeyboardController.class);

    private final GameWorld game;
    private final HandbookRenderer handbook;
    private final InventoryHUDRenderer inventory;
    private final InventoryHUDRenderer giftInventory;
    private final Runnable backToMenu;
    private final GameMusic music = GameMusic.getInstance();
    private final EnumSet<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    private final EnumSet<KeyCode> movementKeys = EnumSet.noneOf(KeyCode.class);
    private double walkSpeed = 5.0;
    private double explorationSeconds;
    private Point2D pointer;
    private RebuttalBladeStroke rebuttalBlade;
    private final SoundEffects effects = new SoundEffects();
    private final VideoPlayer video = VideoPlayer.getInstance();
    private final PauseTransition impact = new PauseTransition(Duration.millis(TruthBulletEffects.TRAVEL_MILLIS));
    public GameKeyboardController(GameWorld game, InventoryHUDRenderer inventory,
                                  InventoryHUDRenderer giftInventory, Runnable backToMenu) {
        this.game = game;
        this.handbook = new HandbookRenderer(game);
        this.inventory = inventory;
        this.giftInventory = giftInventory;
        this.backToMenu = backToMenu;
        game.getDialogueManager().setEndVideoHandler((path, after) -> video.play(path, () -> {
            after.run();
            advanceTrialAfterDialogue();
        }));
        effects.preloadAll();
    }

    public HandbookRenderer handbook() { return handbook; }

    public void release(KeyCode key) {
        held.remove(key);
        movementKeys.remove(key);
    }

    public void clearKeys() {
        held.clear();
        movementKeys.clear();
    }

    public boolean pauseForVideo() {
        if (!video.isActive()) return false;
        music.setPaused(true);
        clearKeys();
        return true;
    }

    public boolean update(long now, double elapsed) {
        if (pauseForVideo()) return false;
        if (handbook.isOpen()) return true;

        var trial = game.getTrialManager();
        trial.tickArgumentRound(now);
        var dialogue = game.getDialogueManager();
        if (dialogue.pausesMusic()) {
            music.setPaused(true);
        } else {
            music.play(game.getCurrent_phaze(), trial.getCurrentState(), trial.getCurrentMusic());
            music.setPaused(false);
        }
        updateExploration(elapsed);
        return true;
    }

    public void afterRender() {
        if (handbook.isOpen()) return;
        var trial = game.getTrialManager();
        if (trial.isActive() && !trial.hasFailed()) {
            if (TrialHUDRenderer.isCorrectHitFinished()) {
                TrialHUDRenderer.resetCorrectHitFinished();
                finishTrialMinigame();
            } else if (!trial.isCaseFileOpen() && trial.getActiveRebuttal() != null
                    && SlashRebuttalRenderer.isSuccessAnimationFinished(trial.getActiveRebuttal(), System.nanoTime())) {
                finishTrialMinigame();
            }
        }

        var dialogue = game.getDialogueManager();
        if (dialogue.isActive() && dialogue.pendingChoice() == null && dialogue.pendingGift() == null && dialogue.isAuto() && !dialogue.isVoicePlaying()
                && dialogue.playback().autoReady(System.nanoTime())) advanceDialogue();
    }

    public DaytimeHudState daytimeHud() {
        return new DaytimeHudState(game.getCurrent_chapter().toString(), game.getCurrent_phaze().toString(),
                explorationSeconds, music.getCurrentTrack());
    }

    public boolean isExplorationInventoryOpen() {
        return game.isInventoryOpen() && !game.getTrialManager().isActive() && !game.getDialogueManager().isActive();
    }

    public boolean usesCustomCursor() {
        var trial = game.getTrialManager();
        if (!trial.isActive() || trial.isCaseFileOpen() || trial.hasFailed()) return false;

        var rebuttal = trial.getActiveRebuttal();
        return trial.getCurrentState() == TrialState.NONSTOP_DEBATE
                || (rebuttal != null && rebuttal.getInterlude() == null && !rebuttal.isFinished());
    }

    public void close() {
        handbook.close();
        clearKeys();
        clearPointer();
        game.getTrialManager().stopTrialTimer();
        game.getDialogueManager().endDialogue();
        video.stop();
        music.stop();
        stopEffects();
        TrialHUDRenderer.resetCorrectHitFinished();
        SlashRebuttalRenderer.hide();
    }

    public void setWalkSpeed(double speed) {
        walkSpeed = speed;
    }

    public double getWalkSpeed() {
        return walkSpeed;
    }

    private void updateExploration(double elapsed) {
        var player = game.getPlayer();
        var map = game.getCurrentMap();
        if (player == null) return;
        if (game.getTrialManager().isActive() || map == null) {
            movementKeys.clear();
            player.updateWalk(0, 0, elapsed);
            return;
        }
        explorationSeconds += elapsed;
        if (game.getDialogueManager().isActive() || game.isInventoryOpen()) {
            movementKeys.clear();
        }

        int horizontal = (movementKeys.contains(KeyCode.D) ? 1 : 0)
                - (movementKeys.contains(KeyCode.A) ? 1 : 0);
        int vertical = (movementKeys.contains(KeyCode.S) ? 1 : 0)
                - (movementKeys.contains(KeyCode.W) ? 1 : 0);
        double length = Math.hypot(horizontal, vertical);
        if (length == 0 || elapsed == 0) {
            player.updateWalk(0, 0, elapsed);
            return;
        }

        double speed = movementKeys.contains(KeyCode.SHIFT) ? walkSpeed * 1.6 : walkSpeed;
        double distance = speed * elapsed / length;
        double originalX = player.getX();
        double originalY = player.getY();
        double x = originalX + horizontal * distance;
        double y = originalY + vertical * distance;
        if (horizontal != 0 && map.canMoveTo(x, originalY)) {
            player.setPosition(x, originalY);
        }
        if (vertical != 0 && map.canMoveTo(player.getX(), y)) {
            player.setPosition(player.getX(), y);
        }
        player.updateWalk(player.getX() - originalX, player.getY() - originalY, elapsed);
    }

    public void trackPointer(GameViewport view, Point2D position) {
        pointer = position;
        updateAim(view);
    }

    public void clearPointer() {
        pointer = null;
        updateAim(null);
    }

    public void updateAim(GameViewport view) {
        if (handbook.isOpen()) return;
        var trial = game.getTrialManager();
        if (!trial.isActive() || trial.getActiveRebuttal() == null || trial.isCaseFileOpen() || trial.hasFailed()) {
            SlashRebuttalRenderer.hide();
        }

        if (view == null || pointer == null || pointer.getX() < 0 || pointer.getY() < 0
                || pointer.getX() > view.width() * view.scale() || pointer.getY() > view.height() * view.scale()) {
            inventory.pointAt(Double.NaN, Double.NaN);
            giftInventory.pointAt(Double.NaN, Double.NaN);
            TrialHUDRenderer.setMousePosition(Double.NaN, Double.NaN);
            updateRebuttalBlade(null, null);
            return;
        }

        Point2D aim = new Point2D(view.gameX(pointer.getX()), view.gameY(pointer.getY()));
        if (game.getDialogueManager().pendingGift() != null) giftInventory.pointAt(aim.getX(), aim.getY());
        else if (isExplorationInventoryOpen()) inventory.pointAt(aim.getX(), aim.getY());
        TrialHUDRenderer.setMousePosition(aim.getX(), aim.getY());
        updateRebuttalBlade(view, aim);
    }

    public void handleClick(GameViewport view, MouseEvent event) {
        boolean primary = event.getButton() == MouseButton.PRIMARY;
        boolean secondary = event.getButton() == MouseButton.SECONDARY;
        if (view == null || !event.isStillSincePress() || (!primary && !secondary) || video.isActive()) return;
        if (handbook.isOpen()) {
            if (secondary) handbook.close();
            else handbook.click(view, view.gameX(event.getX()), view.gameY(event.getY()), event.getClickCount());
            event.consume();
            return;
        }

        var trial = game.getTrialManager();
        var dialogue = game.getDialogueManager();
        if (dialogue.pendingGift() != null || isExplorationInventoryOpen()) {
            if (primary) handleInventoryClick(view, event);
        } else if (dialogue.pendingChoice() != null) {
            if (primary && dialogue.choose(DialogueChoiceRenderer.optionAt(view, dialogue,
                    view.gameX(event.getX()), view.gameY(event.getY())))) {
                playDialogueAdvance();
            }
        } else if (trial.isCaseFileOpen()) {
            if (primary) {
                CaseFileRenderer.selectAt(view, trial, view.gameX(event.getX()), view.gameY(event.getY()));
            }
        } else if (trial.getActiveRebuttal() != null) {
            if (trial.getActiveRebuttal().getInterlude() != null && primary) {
                confirmRebuttalInterlude();
            } else {
                trackPointer(view, new Point2D(event.getX(), event.getY()));
                slash(secondary || event.isShiftDown());
            }
        } else if (primary) {
            if (game.getDialogueManager().isActive()) {
                advanceDialogue();
            } else if (trial.isActive() && !trial.hasFailed() && trial.getCurrentState() == TrialState.NONSTOP_DEBATE) {
                trackPointer(view, new Point2D(event.getX(), event.getY()));
                shootTruthBullet();
            }
        }
        event.consume();
    }

    public void handleScroll(GameViewport view, ScrollEvent event) {
        if (video.isActive()) {
            event.consume();
        } else if (handbook.isOpen()) {
            if (view != null) handbook.wheel(view, view.gameX(event.getX()), event.getDeltaY());
            event.consume();
        } else if (event.getDeltaY() != 0) {
            var dialogue = game.getDialogueManager();
            if (dialogue.pendingGift() != null && view != null) {
                giftInventory.scroll(view, game.giftItems(), view.gameX(event.getX()), view.gameY(event.getY()), event.getDeltaY());
                event.consume();
            } else if (dialogue.pendingChoice() != null) {
                dialogue.moveChoice(event.getDeltaY() < 0 ? 1 : -1);
                event.consume();
            } else if (view != null && isExplorationInventoryOpen()) {
                inventory.scroll(view, game.getPlayer().getInventory(),
                        view.gameX(event.getX()), view.gameY(event.getY()), event.getDeltaY());
                event.consume();
            } else if (game.getTrialManager().isCaseFileOpen()) {
                game.getTrialManager().moveEvidenceSelection(event.getDeltaY() < 0 ? 1 : -1);
                event.consume();
            }
        }
    }

    private void advanceDialogue() {
        var dialogue = game.getDialogueManager();
        dialogue.confirm(System.nanoTime());
        playDialogueAdvance();
    }

    private void playDialogueAdvance() {
        effects.play("textadvance.wav", 1);
        advanceTrialAfterDialogue();
    }

    private void advanceTrialAfterDialogue() {
        var dialogue = game.getDialogueManager();
        if (!video.isActive() && game.getTrialManager().isActive()) {
            game.getTrialManager().advanceAfterDialogue(dialogue);
            handleTrialFinished();
        }
    }

    private void updateRebuttalBlade(GameViewport view, Point2D pointer) {
        var trial = game.getTrialManager();
        var round = trial.getActiveRebuttal();
        boolean aiming = pointer != null && round != null && round.getInterlude() == null
                && !round.isFinished() && !trial.isCaseFileOpen() && !trial.hasFailed();
        rebuttalBlade = aiming ? RebuttalBlade.stroke(view, pointer) : null;
        SlashRebuttalRenderer.setBlade(rebuttalBlade);
    }

    private void slash(boolean evidence) {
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
            case PARTIAL, CUT -> effects.play("slice.wav", .6);
            case DEFLECTED -> effects.play("wronghit.wav", .55);
            case SUCCESS -> effects.play("finalslice.wav", .7);
        }
    }

    private void confirmRebuttalInterlude() {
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

    private void finishTrialMinigame() {
        game.getTrialManager().continueAfterMinigame(game.getDialogueManager());
        handleTrialFinished();
    }

    private void stopEffects() {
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
        KeyCode code = keyEvent.getCode();
        if (keyEvent.isControlDown() && code == KeyCode.M) {
            keyEvent.consume();
            backToMenu.run();
            return;
        }
        if (video.isActive()) {
            if (code == KeyCode.ENTER || code == KeyCode.SPACE) video.finish();
            keyEvent.consume();
            return;
        }

        if (handbook.isOpen()) {
            handbook.key(code, held.add(code));
            keyEvent.consume();
            return;
        }
        if (trackMovementKey(keyEvent)) return;
        boolean firstPress = held.add(code);
        var dialogue = game.getDialogueManager();
        var trial = game.getTrialManager();
        boolean trialActive = trial.isActive();
        boolean reading = dialogue.isActive() && dialogue.pendingGift() == null
                && (!trialActive || trial.getCurrentState() == TrialState.DIALOGUE
                    || trial.getCurrentState() == TrialState.CHOICE);
        boolean exploring = !trialActive && !dialogue.isActive();
        if (!keyEvent.isShortcutDown() && ((code == KeyCode.B && (reading || exploring))
                || (code == KeyCode.R && exploring))) {
            if (firstPress) {
                movementKeys.clear();
                handbook.open(code == KeyCode.R);
            }
            keyEvent.consume();
            return;
        }
        if (dialogue.pendingGift() != null || isExplorationInventoryOpen()) {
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
                case W, UP -> dialogue.moveChoice(-1);
                case S, DOWN -> dialogue.moveChoice(1);
                case SPACE, ENTER -> {
                    advanceDialogue();
                }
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

    private boolean trackMovementKey(KeyEvent event) {
        if (game.isInventoryOpen() || game.getTrialManager().isActive() || game.getDialogueManager().isActive()) {
            return false;
        }
        switch (event.getCode()) {
            case W, A, S, D, SHIFT -> {
                movementKeys.add(event.getCode());
                event.consume();
                return true;
            }
            default -> { return false; }
        }
    }

    private void handleInventoryClick(GameViewport view, MouseEvent event) {
        double x = view.gameX(event.getX()), y = view.gameY(event.getY());
        var dialogue = game.getDialogueManager();
        boolean gifts = dialogue.pendingGift() != null;
        if (InventoryLayout.fit(view).closeButton().contains(x, y)) {
            if (gifts) dialogue.cancelGift();
            else game.toggleInventory();
            return;
        }
        var menu = gifts ? giftInventory : inventory;
        var items = gifts ? game.giftItems() : game.getPlayer().getInventory();
        if (menu.selectAt(view, items, x, y) && gifts && event.getClickCount() == 2) giveSelectedGift();
    }

    private void handleInventoryInput(KeyEvent event, boolean firstPress) {
        var dialogue = game.getDialogueManager();
        boolean gifts = dialogue.pendingGift() != null;
        var items = gifts ? game.giftItems() : game.getPlayer().getInventory();
        var menu = gifts ? giftInventory : inventory;
        switch (event.getCode()) {
            case TAB, ESCAPE -> {
                if (firstPress) {
                    if (gifts) dialogue.cancelGift();
                    else game.toggleInventory();
                }
            }
            case ENTER -> {
                if (gifts && firstPress) giveSelectedGift();
            }
            case LEFT, A -> menu.move(items, -1, 0);
            case RIGHT, D -> menu.move(items, 1, 0);
            case UP, W -> menu.move(items, 0, -1);
            case DOWN, S -> menu.move(items, 0, 1);
            case Q -> menu.changePage(items, -1);
            case E -> menu.changePage(items, 1);
            case PAGE_UP -> menu.scrollDescription(-1);
            case PAGE_DOWN -> menu.scrollDescription(1);
        }
        event.consume();
    }

    private void giveSelectedGift() {
        if (game.giveDialogueGift(giftInventory.selectedItem(game.giftItems()))) playDialogueAdvance();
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
                case SPACE -> shootTruthBullet();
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

    private void shootTruthBullet() {
        var trial = game.getTrialManager();
        var debate = trial.getActiveDebate();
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
