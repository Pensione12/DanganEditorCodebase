package org.example.UI.View;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.UI.Controllers.GameKeyboardController;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.example.UI.View.Renderers.DynamicRenderer;
import org.example.UI.View.Renderers.HUD.DaytimeHUDRenderer;
import org.example.UI.View.Renderers.HUD.DialogueHUDRenderer;
import org.example.UI.View.Renderers.HUD.InventoryHUDRenderer;
import org.example.UI.View.Renderers.HUD.TrialHUDRenderer;
import org.example.World.GameWorld;
import org.example.utils.VideoPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Owns the JavaFX scene and renders the current game state. */
public class GameView {
    private static final Logger LOG = LoggerFactory.getLogger(GameView.class);

    private final GameWorld world;
    private final Scene scene;
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final AnimationTimer timer;
    private final VideoPlayer video = VideoPlayer.getInstance();
    private final InventoryHUDRenderer inventory = new InventoryHUDRenderer();
    private final InventoryHUDRenderer giftInventory = new InventoryHUDRenderer();
    private final GameKeyboardController controller;
    private final ChangeListener<Boolean> focusListener;
    private Stage stage;
    private long prevTick;

    public GameView(GameWorld world, Runnable backToMenu) {
        LOG.info("INFO: Starting UI...");
        this.world = world;

        canvas = new Canvas(GameViewport.BASE_WIDTH, GameViewport.BASE_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        var pane = new StackPane(canvas);
        canvas.setManaged(false);
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());
        pane.getChildren().add(videoLayer());
        scene = new Scene(pane, GameViewport.BASE_WIDTH, GameViewport.BASE_HEIGHT);

        controller = new GameKeyboardController(world, inventory, giftInventory, backToMenu);
        focusListener = (property, wasFocused, isFocused) -> {
            if (!isFocused) controller.clearKeys();
        };

        scene.setOnKeyPressed(controller);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> controller.release(event.getCode()));
        scene.setOnMouseMoved(event -> controller.trackPointer(viewport(),
                canvas.sceneToLocal(event.getSceneX(), event.getSceneY())));
        scene.setOnMouseDragged(scene.getOnMouseMoved());
        canvas.setOnMouseClicked(event -> controller.handleClick(viewport(), event));
        canvas.setOnScroll(event -> controller.handleScroll(viewport(), event));
        canvas.setOnMouseExited(event -> controller.clearPointer());

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - prevTick <= 15_000_000) return;

                double elapsed = prevTick == 0 ? 0 : Math.min((now - prevTick) / 1_000_000_000.0, 0.05);
                prevTick = now;
                if (controller.update(now, elapsed)) {
                    render();
                    controller.afterRender();
                } else {
                    scene.setCursor(Cursor.DEFAULT);
                }
            }
        };
    }

    private StackPane videoLayer() {
        var media = new MediaView();
        media.mediaPlayerProperty().bind(video.playerProperty());
        media.visibleProperty().bind(video.showingVideoProperty());
        media.setPreserveRatio(true);
        var layer = new StackPane(media);
        layer.setStyle("-fx-background-color: black;");

        media.fitWidthProperty().bind(layer.widthProperty());
        media.fitHeightProperty().bind(layer.heightProperty());
        layer.visibleProperty().bind(video.activeProperty());
        return layer;
    }

    public void show(Stage stage) {
        this.stage = stage;
        if (controller.pauseForVideo()) scene.setCursor(Cursor.DEFAULT);
        stage.setScene(scene);
        stage.focusedProperty().addListener(focusListener);
        stage.show();
        canvas.requestFocus();
        timer.start();
    }

    public void close() {
        if (stage == null) return;
        stage.focusedProperty().removeListener(focusListener);
        stage = null;
        timer.stop();
        prevTick = 0;
        controller.close();
    }

    private GameViewport viewport() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        return width > 0 && height > 0 ? GameViewport.fit(width, height) : null;
    }

    public void render() {
        GameViewport view = viewport();
        if (view == null) return;
        view.apply(gc);
        if (controller.handbook().isOpen()) {
            scene.setCursor(Cursor.DEFAULT);
            controller.handbook().render(gc, view);
            return;
        }

        controller.updateAim(view);
        scene.setCursor(controller.usesCustomCursor() ? Cursor.NONE : Cursor.DEFAULT);

        boolean trialActive = world.getTrialManager().isActive();
        gc.setFill(trialActive ? Color.rgb(18, 17, 27) : Color.WHITE);
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        if (trialActive) {
            TrialHUDRenderer.render(gc, world, view);
            drawGiftInventory(view);
            return;
        }

        var hud = controller.daytimeHud();
        if (!BackgroundRenderer.drawDialogue(gc, view, world.getDialogueManager().getBackground())) {
            drawMap(view, hud.animationSeconds());
        }
        DaytimeHUDRenderer.render(gc, view, hud);
        if (controller.isExplorationInventoryOpen()) {
            inventory.render(gc, view, world.getPlayer().getInventory());
        }
        DialogueHUDRenderer.render(gc, world, view);
        drawGiftInventory(view);
    }

    private void drawGiftInventory(GameViewport view) {
        if (world.getDialogueManager().pendingGift() != null) {
            giftInventory.renderGifts(gc, view, world.giftItems());
        }
    }

    private void drawMap(GameViewport view, double explorationSeconds) {
        if (world.getCurrentMap() == null) return;

        var background = world.getBackgrounds().get(world.getCurrentMap().getId());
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
    }

    public Scene getScene() {
        return scene;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
