package org.example.UI.View;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.example.States.TrialState;
import org.example.Trial.NonStopDebate;
import org.example.UI.Controllers.GameKeyboardController;
import org.example.UI.Controllers.GameOnReleasedContoller;
import org.example.UI.View.Renderers.DynamicRenderer;
import org.example.UI.View.Renderers.HUD.DaytimeHUDRenderer;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.UI.View.Renderers.HUD.InventoryHUDRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.World.GameWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Main view class of the game.
 * Simple version: if trial is active, render trial screen instead of map screen.
 */
public class GameView {
    private static final Logger LOG = LoggerFactory.getLogger(GameView.class);

    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final double SCALE = 2.0;

    private long prevTick;

    private final GameWorld world;

    private final Scene scene;
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final AnimationTimer timer;

    private final Map<String, WritableImage> backgrounds;

    public GameView(GameWorld world)  {
        LOG.info("INFO: Starting UI...");
        this.world = world;
        this.backgrounds = world.getBackgrounds();

        canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        Pane pane = new Pane(canvas);
        scene = new Scene(pane, WINDOW_WIDTH, WINDOW_HEIGHT);

        scene.setOnKeyPressed(new GameKeyboardController(world));
        scene.setOnKeyReleased(new GameOnReleasedContoller(world));

        scene.setOnMouseMoved(event -> {
            TrialHUDRenderer.setMousePosition(event.getX(), event.getY());
        });

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - prevTick > 15_000_000) {
                    prevTick = now;

                    if (!world.getTrialManager().isActive()) {
                        world.getPlayer().animupdate();
                    }

                    render();
                }
            }
        };
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.show();
        timer.start();
        canvas.requestFocus();
    }

    public void render() {
        gc.clearRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        if (world.getTrialManager().isActive()) {
            TrialHUDRenderer.render(gc, world, WINDOW_WIDTH, WINDOW_HEIGHT);

            if (TrialHUDRenderer.isCorrectHitFinished()) {
                TrialHUDRenderer.resetCorrectHitFinished();
                world.getTrialManager().continueAfterMinigame(world.getDialogueManager());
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
        gc.scale(SCALE, SCALE);

        double offsetX = (WINDOW_WIDTH / SCALE - background.getWidth()) / 2.0;
        double offsetY = (WINDOW_HEIGHT / SCALE - background.getHeight()) / 2.0;

        gc.translate(offsetX, offsetY);

        gc.drawImage(background, 0, 0);
        DynamicRenderer.render(gc, world);
        InventoryHUDRenderer.render(gc, world);

        gc.restore();

        DaytimeHUDRenderer.render(gc, world);
        DialogueHUDRenderer.render(gc, world, WINDOW_WIDTH, WINDOW_HEIGHT);
    }

    public Scene getScene() {
        return scene;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
