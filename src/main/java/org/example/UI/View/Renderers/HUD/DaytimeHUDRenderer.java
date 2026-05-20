package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.World.GameWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DaytimeHUDRenderer {
    private static final Logger LOG = LoggerFactory.getLogger(DaytimeHUDRenderer.class);

    private static final Image daytimeHudImage = new Image("/GameAssets/HUD/daytime_transparent.png");
    private static final Image sun_start = new Image("/GameAssets/HUD/sun 1.png");
    private static final Image sun_mid = new Image("/GameAssets/HUD/sun 2.png");
    private static final Image sun_end = new Image("/GameAssets/HUD/sun 3.png");
    private static final Image ring = new Image("/GameAssets/HUD/rings.png");
    private static double ringAngle = 0;

    private static int animationCounter = 0;

    /**
     * Renders the daytime overlay shown during normal exploration.
     * This HUD displays the current chapter/day information and animated decorations
     * elements such as the sun and rotating ring. It is drawn after the map has
     * been rendered so that it appears on layer above the world.
     */
    public static void render(GraphicsContext gc, GameWorld world) {
        if(daytimeHudImage == null) {
            LOG.warn("WARNING: DaytimeHUD is null");
            return;
        }

        gc.drawImage(daytimeHudImage, 0, 0, 800, 600);
        drawSunAnimation(gc);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        gc.setFill(Color.BLACK);
        gc.fillText(String.format("%s", world.getCurrent_chapter()), 550, 42);

        gc.setFill(Color.rgb(40, 40, 40));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText(world.getCurrent_phaze().toString().toUpperCase(),  570, 65);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
    }

    private static void drawSunAnimation(GraphicsContext gc) {

        if (sun_start == null || sun_mid == null || sun_end == null) {
            LOG.warn("INFO: Decoration for sun are null");
            return;
        }

        Image[] sunFrames = {sun_start, sun_mid, sun_end};

        animationCounter++;

        int speed = 20;
        int frameIndex = (animationCounter / speed) % sunFrames.length;

        Image currentFrame = sunFrames[frameIndex];
        drawRotatingRing(gc);
        gc.drawImage(currentFrame, 725,  25, 64, 64);
    }

    private static void drawRotatingRing(GraphicsContext gc) {
        if (ring == null) {
            LOG.warn("WARNING: Ring image is null");
            return;
        }

        ringAngle += 0.8;

        double x = 685;
        double y = -30;
        double w = 170;
        double h = 180;

        double centerX = x + w / 2;
        double centerY = y + h / 2;
        gc.save();
        gc.translate(centerX, centerY);
        gc.rotate(ringAngle);
        gc.drawImage(ring, -w / 2, -h / 2, w, h);
        gc.restore();
    }
}