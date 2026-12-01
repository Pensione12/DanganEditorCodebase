package org.example.UI.View;


import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;

import javafx.scene.control.Label;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import org.example.UI.View.Renderers.HUD.HudLayout;
import org.example.utils.GameMusic;

import java.util.List;
import java.util.function.BooleanSupplier;

import static org.example.UI.View.GameViewport.BASE_WIDTH;

public final class MainMenu {
    private static final HudLayout UI = HudLayout.section("mainMenu");

    private final Scene scene;
    private final Button start;

    public MainMenu(BooleanSupplier newGame, Runnable exit) {
        double width = UI.number("imageWidth", 1672);
        double height = UI.number("imageHeight", 941);
        var image = UI.image("backgroundImage", "/GameAssets/HUD/mainmenu.png");
        var art = new ImageView(image);
        art.setFitWidth(width);
        art.setFitHeight(height);
        art.setMouseTransparent(true);

        start = button("START", "start", 974, 439, 612, 94, 55, image == null);
        var editor = button("EDITOR", "editor", 950, 570, 636, 91, 56, image == null);
        var settings = button("SETTINGS", "settings", 946, 696, 639, 91, 56, image == null);
        var status = new Label();
        status.getStyleClass().add("menu-status");
        status.relocate(UI.number("statusX", 980), UI.number("statusY", 810));

        start.setOnAction(event -> {
            status.setText("");
            if (!newGame.getAsBoolean()) status.setText("Could not load the first scene.");
        });

        var scale = new Scale();
        var content = new Group(art);
        if (image != null) {
            var inactiveStart = inactiveStart(image, width, height, start);
            inactiveStart.visibleProperty().bind(start.focusedProperty().not());
            content.getChildren().add(inactiveStart);
        }
        content.getChildren().addAll(start, editor, settings, status);
        content.setManaged(false);
        content.getTransforms().add(scale);

        var root = new Pane(content) {
            @Override
            protected void layoutChildren() {
                double zoom = Math.min(getWidth() / width, getHeight() / height);
                scale.setX(zoom);
                scale.setY(zoom);
                content.setTranslateX((getWidth() - width * zoom) / 2);
                content.setTranslateY((getHeight() - height * zoom) / 2);
            }
        };
        root.getStyleClass().add("main-menu");
        scene = new Scene(root, BASE_WIDTH, BASE_WIDTH * height / width);
        scene.getStylesheets().add(MainMenu.class.getResource("/GameAssets/HUD/main-menu.css").toExternalForm());

        var buttons = List.of(start, editor, settings);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            int index = buttons.indexOf(scene.getFocusOwner());
            switch (event.getCode()) {
                case W, UP -> buttons.get(Math.floorMod(index < 0 ? 0 : index - 1, buttons.size())).requestFocus();
                case S, DOWN -> buttons.get((index + 1) % buttons.size()).requestFocus();
                case ENTER -> buttons.get(Math.max(0, index)).fire();
                case ESCAPE -> exit.run();
                default -> { return; }
            }
            event.consume();
        });
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.show();
        start.requestFocus();
    }

    private static Button button(String text, String id, double x, double y, double width, double height,
                                 double slope, boolean fallback) {
        x = UI.number(id + "X", x);
        y = UI.number(id + "Y", y);
        width = UI.number(id + "Width", width);
        height = UI.number(id + "Height", height);
        slope = UI.number(id + "Slope", slope);
        var button = new Button(fallback ? text : "");
        button.setId(id);
        button.setAccessibleText(text);
        button.getStyleClass().add(fallback ? "menu-fallback" : "menu-hotspot");
        button.setShape(new Polygon(slope, 0, width, 0, width - slope, height, 0, height));
        button.setPickOnBounds(false);
        button.setOnMouseEntered(event -> button.requestFocus());
        button.setPrefSize(width, height);
        button.relocate(x, y);
        return button;
    }

    /** Muting the red printed on START lets the focus outline identify the current choice. */
    private static ImageView inactiveStart(Image image, double width, double height, Button start) {
        double sx = image.getWidth() / width;
        double sy = image.getHeight() / height;
        int left = (int) Math.clamp((start.getLayoutX() - 24) * sx, 0, image.getWidth() - 1);
        int top = (int) Math.clamp((start.getLayoutY() - 24) * sy, 0, image.getHeight() - 1);
        int w = (int) Math.clamp((start.getPrefWidth() + 48) * sx, 1, image.getWidth() - left);
        int h = (int) Math.clamp((start.getPrefHeight() + 48) * sy, 1, image.getHeight() - top);
        var reader = image.getPixelReader();
        var muted = new WritableImage(reader, left, top, w, h);
        var writer = muted.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color color = reader.getColor(left + x, top + y);
                if (color.getRed() > Math.max(color.getGreen(), color.getBlue()) + .04) {
                    writer.setColor(x, y, Color.hsb(210, color.getSaturation() * .66,
                            color.getBrightness() * .59, color.getOpacity()));
                }
            }
        }
        var overlay = new ImageView(muted);
        overlay.setFitWidth(w / sx);
        overlay.setFitHeight(h / sy);
        overlay.relocate(left / sx, top / sy);
        overlay.setMouseTransparent(true);
        return overlay;
    }
}
