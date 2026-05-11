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
import org.example.UI.Controllers.GameKeyboardController;
import org.example.UI.Controllers.GameOnReleasedContoller;
import org.example.UI.View.Renderers.DynamicRenderer;
import org.example.UI.View.Renderers.HUD.DaytimeHUDRenderer;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.World.GameWorld;

import java.util.Map;

/**
 * Main view class of the game
 * This class owns the JavaFX canvas and graphics context, manages the scene,
 * and controls the render loop using Animationtimer

 * Rendering is divided into multiple steps:
 * - clearing previous frame
 * - applying changes
 * - if background changes, changes it, if not ignores
 * - renders dynamic objects
 * - renders UI objects
 * It reads the current state from {@link org.example.World.GameWorld} and visualizes it
 */
public class GameView {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final double SCALE = 2.0;
    private long prevTick;

    private final GameWorld world;
    private final Scene scene;
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final Map<String, WritableImage> backgrounds;
    private final AnimationTimer timer;

    public GameView(GameWorld world, Map<String, WritableImage> backgrounds) {
        this.world = world;
        this.backgrounds = backgrounds;

        canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        Pane pane = new Pane(canvas);
        scene = new Scene(pane, WINDOW_WIDTH, WINDOW_HEIGHT);

        scene.setOnKeyPressed(new GameKeyboardController(world));
        scene.setOnKeyReleased(new GameOnReleasedContoller(world));

        scene.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (event.getButton() == MouseButton.PRIMARY
                        && world.getDialogueManager().isActive()) {
                    if (DialogueHUDRenderer.isTyping()) {
                        DialogueHUDRenderer.finishTyping();
                    } else {
                        world.getDialogueManager().nextLine();
                    }
                }
            }
        });

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - prevTick > 15_000_000) {
                    prevTick = now;
                    world.getPlayer().animupdate();
                    render();
                }
            }
        };
    }

    /**
     * Displays the game view   starts the render loop
     *
     * @param stage app window
     */

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.show();
        timer.start();

        canvas.requestFocus();
    }

    /**
     * Renders a single frame of the game
     * The method clears the canvas, applies world transformation
     * draws the static background, and then renders dynamic entities and then draws UI elements
     */
    public void render() {
        if (world.getCurrentMap() == null) {
            return;
        }

        WritableImage background =
                backgrounds.get(world.getCurrentMap().getId());

        if (background == null) {
            return;
        }

        gc.clearRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        gc.save();
        gc.setImageSmoothing(false);
        gc.scale(SCALE, SCALE);

        double offsetX = (WINDOW_WIDTH / SCALE - background.getWidth()) / 2.0;
        double offsetY = (WINDOW_HEIGHT / SCALE - background.getHeight()) / 2.0;

        gc.translate(offsetX, offsetY);

        gc.drawImage(background, 0, 0);
        DynamicRenderer.render(gc, world);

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
