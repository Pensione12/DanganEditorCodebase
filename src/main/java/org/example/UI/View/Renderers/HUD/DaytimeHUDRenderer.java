package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.UI.View.GameViewport;
import org.example.World.GameWorld;
import org.example.utils.ImageLoader;

/** Draws the exploration HUD over the map. */
public class DaytimeHUDRenderer {
    private static final Image HUD = ImageLoader.load("/GameAssets/HUD/daytime_transparent.png");
    private static final Image[] SUN_FRAMES = {
            ImageLoader.load("/GameAssets/HUD/sun 1.png"),
            ImageLoader.load("/GameAssets/HUD/sun 2.png"),
            ImageLoader.load("/GameAssets/HUD/sun 3.png")
    };
    private static final Image RING = ImageLoader.load("/GameAssets/HUD/rings.png");

    public static void render(GraphicsContext gc, GameWorld world, GameViewport view, double seconds) {
        view.frame(gc, HUD, 142, 282, 120, 90);
        gc.save();
        gc.translate(-view.left(), view.top());
        drawSunAnimation(gc, seconds);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(world.getCurrent_chapter().toString(), 550, 42);

        gc.setFill(Color.rgb(40, 40, 40));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText(world.getCurrent_phaze().toString(), 570, 65);
        gc.restore();
    }

    private static void drawSunAnimation(GraphicsContext gc, double seconds) {
        double ringWidth = 170;
        double ringHeight = ringWidth * RING.getHeight() / RING.getWidth();
        gc.save();
        gc.translate(770, 60);
        gc.rotate((seconds * 48) % 360);
        gc.drawImage(RING, -ringWidth / 2, -ringHeight / 2, ringWidth, ringHeight);
        gc.restore();

        Image sun = SUN_FRAMES[(int) (seconds * 3) % SUN_FRAMES.length];
        double sunHeight = 64 * sun.getHeight() / sun.getWidth();
        gc.drawImage(sun, 725, 57 - sunHeight / 2, 64, sunHeight);
    }
}
