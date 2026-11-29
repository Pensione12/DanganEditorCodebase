package org.example.UI.View;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.States.TrialState;
import org.example.UI.View.Renderers.HUD.Records.DaytimeHudState;
import org.example.utils.GameMusic;
import org.example.UI.Controllers.GameKeyboardController;
import org.example.UI.View.Renderers.DynamicRenderer;
import org.example.UI.View.Renderers.HUD.DaytimeHUDRenderer;
import org.example.UI.View.Renderers.HUD.CaseFileRenderer;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.UI.View.Renderers.HUD.InventoryHUDRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.UI.View.Renderers.HUD.SlashRebuttalRenderer;
import org.example.World.GameWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;
import java.util.Map;

/**
 * Main view class of the game.
 * Simple version: if trial is active, render trial screen instead of map screen.
 */
public class GameView {
    private static final Logger LOG = LoggerFactory.getLogger(GameView.class);
    private static final double WALK_SPEED = 5.0;

    private double pointerSceneX = Double.NaN;
    private double pointerSceneY = Double.NaN;

    private long prevTick;
    private double explorationSeconds;

    private final GameWorld world;

    private final Scene scene;
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final AnimationTimer timer;
    private final GameMusic music = new GameMusic();
    private final GameKeyboardController keyboard;
    private final InventoryHUDRenderer inventory = new InventoryHUDRenderer();
    private final EnumSet<KeyCode> movementKeys = EnumSet.noneOf(KeyCode.class);

    private final Map<String, WritableImage> backgrounds;

    public GameView(GameWorld world)  {
        LOG.info("INFO: Starting UI...");
        this.world = world;
        this.backgrounds = world.getBackgrounds();

        canvas = new Canvas(GameViewport.BASE_WIDTH, GameViewport.BASE_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        Pane pane = new Pane(canvas);
        canvas.setManaged(false);
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());
        scene = new Scene(pane, GameViewport.BASE_WIDTH, GameViewport.BASE_HEIGHT);

        keyboard = new GameKeyboardController(world);
        scene.setOnKeyPressed(keyboard);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::trackMovementKey);
        scene.setOnKeyReleased(event -> {
            movementKeys.remove(event.getCode());
            keyboard.release(event.getCode());
        });

        scene.setOnMouseMoved(this::trackPointer);
        scene.setOnMouseDragged(this::trackPointer);
        canvas.setOnMouseClicked(this::handleClick);
        canvas.setOnScroll(event -> {
            if (isExplorationInventoryOpen() && event.getDeltaY() != 0 && canvas.getWidth() > 0 && canvas.getHeight() > 0) {
                GameViewport view = GameViewport.fit(canvas.getWidth(), canvas.getHeight());
                inventory.scroll(view, world.getPlayer().getInventory(), view.gameX(event.getX()), event.getDeltaY());
                event.consume();
            } else if (world.getTrialManager().isCaseFileOpen() && event.getDeltaY() != 0) {
                world.getTrialManager().moveEvidenceSelection(event.getDeltaY() < 0 ? 1 : -1);
                event.consume();
            }
        });
        canvas.setOnMouseExited(event -> {
            pointerSceneX = pointerSceneY = Double.NaN;
            TrialHUDRenderer.setMousePosition(Double.NaN, Double.NaN);
            keyboard.updateRebuttalBlade(null, null);
        });

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - prevTick > 15_000_000) {
                    double elapsed = prevTick == 0 ? 0 : Math.min((now - prevTick) / 1_000_000_000.0, 0.05);
                    prevTick = now;
                    var trial = world.getTrialManager();
                    trial.tickArgumentRound(now);
                    music.play(world.getCurrent_phaze(), trial.getCurrentState(), trial.getCurrentMusic());
                    updateExploration(elapsed);
                    render();
                    var dialogue = world.getDialogueManager();
                    if (dialogue.isActive() && dialogue.isAuto() && !dialogue.isVoicePlaying()
                            && dialogue.playback().autoReady(System.nanoTime())) keyboard.advanceDialogue();
                }
            }
        };
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.focusedProperty().addListener((property, wasFocused, isFocused) -> {
            if (!isFocused) {
                movementKeys.clear();
                keyboard.clearKeys();
            }
        });
        stage.show();
        stage.setOnHidden(event -> {
            movementKeys.clear();
            prevTick = 0;
            timer.stop();
            music.stop();
            keyboard.stopEffects();
        });
        timer.start();
        canvas.requestFocus();
    }

    public void render() {
        double pixelsW = canvas.getWidth(), pixelsH = canvas.getHeight();
        if (pixelsW <= 0 || pixelsH <= 0) return;
        GameViewport view = GameViewport.fit(pixelsW, pixelsH);
        view.apply(gc);

        var trial = world.getTrialManager();
        boolean debate = trial.isActive() && trial.getCurrentState() == TrialState.NONSTOP_DEBATE
                && !trial.isCaseFileOpen() && !trial.hasFailed();
        boolean rebuttal = trial.isActive() && trial.getActiveRebuttal() != null
                && !trial.isCaseFileOpen() && !trial.hasFailed();
        if (!rebuttal) SlashRebuttalRenderer.hide();
        boolean canAim = rebuttal && trial.getActiveRebuttal().getInterlude() == null
                && !trial.getActiveRebuttal().isFinished();
        scene.setCursor(debate || canAim ? Cursor.NONE : Cursor.DEFAULT);
        gc.setFill(trial.isActive() ? Color.rgb(18, 17, 27) : Color.WHITE);
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        if (trial.isActive()) {
            updateAim(view);
            TrialHUDRenderer.render(gc, world, view);
            if (!trial.hasFailed() && TrialHUDRenderer.isCorrectHitFinished()) {
                TrialHUDRenderer.resetCorrectHitFinished();
                trial.continueAfterMinigame(world.getDialogueManager());
            } else if (rebuttal && SlashRebuttalRenderer.isSuccessAnimationFinished(
                    trial.getActiveRebuttal(), System.nanoTime())) {
                keyboard.finishRebuttal();
            }
            return;
        }

        if (world.getCurrentMap() == null) {
            return;
        }

        WritableImage background = backgrounds.get(world.getCurrentMap().getId());
        if (background == null) {
            LOG.warn("WARNING: Backgrounds for levels are empty");
            return;
        }

        gc.save();
        gc.setImageSmoothing(false);
        double zoom = Math.min(view.width() / background.getWidth(), view.height() / background.getHeight());
        gc.translate((GameViewport.BASE_WIDTH - background.getWidth() * zoom) / 2,
                (GameViewport.BASE_HEIGHT - background.getHeight() * zoom) / 2);
        gc.scale(zoom, zoom);
        gc.drawImage(background, 0, 0);
        DynamicRenderer.render(gc, world, explorationSeconds);
        gc.restore();

        DaytimeHudState hud = new DaytimeHudState(
                world.getCurrent_chapter().toString(),
                world.getCurrent_phaze().toString(),
                explorationSeconds,
                music.getCurrentTrack()
        );

        DaytimeHUDRenderer.render(gc, view, hud);
        if (isExplorationInventoryOpen()) inventory.render(gc, view, world.getPlayer().getInventory());
        DialogueHUDRenderer.render(gc, world, view);
    }

    private void trackMovementKey(KeyEvent event) {
        if (isExplorationInventoryOpen()) {
            var items = world.getPlayer().getInventory();
            switch (event.getCode()) {
                case LEFT -> inventory.move(items, -1, 0);
                case RIGHT -> inventory.move(items, 1, 0);
                case UP -> inventory.move(items, 0, -1);
                case DOWN -> inventory.move(items, 0, 1);
                default -> { return; }
            }
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case W, A, S, D -> {
                if (!world.getTrialManager().isActive() && !world.getDialogueManager().isActive()) {
                    movementKeys.add(event.getCode());
                    event.consume();
                }
            }
        }
    }

    void updateExploration(double elapsed) {
        Player player = world.getPlayer();
        GameMap map = world.getCurrentMap();
        if (world.getTrialManager().isActive() || map == null) {
            movementKeys.clear();
            player.updateWalk(0, 0, elapsed);
            return;
        }
        explorationSeconds += elapsed;
        if (world.getDialogueManager().isActive() || world.isInventoryOpen()) {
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

        double distance = WALK_SPEED * elapsed / length;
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

    private boolean isExplorationInventoryOpen() {
        return world.isInventoryOpen() && !world.getTrialManager().isActive() && !world.getDialogueManager().isActive();
    }

    private void handleClick(MouseEvent event) {
        boolean primary = event.getButton() == MouseButton.PRIMARY;
        boolean secondary = event.getButton() == MouseButton.SECONDARY;
        if (!event.isStillSincePress() || (!primary && !secondary)) return;

        var trial = world.getTrialManager();
        if (isExplorationInventoryOpen()) {
            if (primary) {
                GameViewport view = GameViewport.fit(canvas.getWidth(), canvas.getHeight());
                inventory.selectAt(view, world.getPlayer().getInventory(), view.gameX(event.getX()), view.gameY(event.getY()));
            }
        } else if (trial.isCaseFileOpen()) {
            if (primary) {
                GameViewport view = GameViewport.fit(canvas.getWidth(), canvas.getHeight());
                CaseFileRenderer.selectAt(view, trial, view.gameX(event.getX()), view.gameY(event.getY()));
            }
        } else if (trial.getActiveRebuttal() != null) {
            if (trial.getActiveRebuttal().getInterlude() != null && primary) {
                keyboard.confirmRebuttalInterlude();
            } else {
                trackPointer(event);
                keyboard.slash(secondary || event.isShiftDown());
            }
        } else if (primary) {
            if (world.getDialogueManager().isActive()) keyboard.advanceDialogue();
            else if (trial.isActive() && trial.getActiveDebate() != null) {
                trackPointer(event);
                keyboard.handle(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.SPACE, false, false, false, false));
                keyboard.release(KeyCode.SPACE);
            }
        }
        event.consume();
    }

    private void trackPointer(MouseEvent event) {
        pointerSceneX = event.getSceneX();
        pointerSceneY = event.getSceneY();
        if (canvas.getWidth() > 0 && canvas.getHeight() > 0) {
            updateAim(GameViewport.fit(canvas.getWidth(), canvas.getHeight()));
        }
    }

    private void updateAim(GameViewport view) {
        Point2D pointer = canvas.sceneToLocal(pointerSceneX, pointerSceneY);
        if (Double.isFinite(pointer.getX()) && Double.isFinite(pointer.getY()) && canvas.contains(pointer)) {
            Point2D aim = new Point2D(view.gameX(pointer.getX()), view.gameY(pointer.getY()));
            TrialHUDRenderer.setMousePosition(aim.getX(), aim.getY());
            keyboard.updateRebuttalBlade(view, aim);
        } else {
            TrialHUDRenderer.setMousePosition(Double.NaN, Double.NaN);
            keyboard.updateRebuttalBlade(null, null);
        }
    }

    public Scene getScene() {
        return scene;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
