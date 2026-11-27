package org.example.UI.View;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.example.UI.Controllers.GameKeyboardController;
import org.example.UI.Controllers.GameOnReleasedContoller;
import org.example.UI.View.Renderers.DynamicRenderer;
import org.example.World.GameWorld;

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

    private static final double WINDOW_WIDTH;
    private static final double WINDOW_HEIGHT;
    private static final double SCALE;
    private long prevTick;

    private final GameWorld world;
    private final Scene scene;
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final WritableImage background;
    private final AnimationTimer timer;

    public GameView(GameWorld world, WritableImage background) {
//
    }

    /**
     * Displays the game view   starts the render loop
     *
     * @param stage app window
     */
    public void show(Stage stage) {
    }

    /**
     * Renders a single frame of the game
     * The method clears the canvas, applies world transformation
     * draws the static background, and then renders dynamic entities and then draws UI elements
     */
    public void render() {
    }

    public Scene getScene() {
        return scene;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
