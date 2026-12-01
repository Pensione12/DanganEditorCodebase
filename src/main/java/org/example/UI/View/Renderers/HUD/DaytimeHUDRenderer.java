package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.DaytimeHudState;

/** Draws the exploration HUD over the map. */
public class DaytimeHUDRenderer {
    private static final HudLayout LAYOUT = HudLayout.section("daytime");
    private static final Image HUD = LAYOUT.image("frameImage", "/GameAssets/HUD/daytime_transparent.png");
    private static final Image[] SUN_FRAMES = {
            LAYOUT.image("sunFrame1", "/GameAssets/HUD/sun 1.png"),
            LAYOUT.image("sunFrame2", "/GameAssets/HUD/sun 2.png"),
            LAYOUT.image("sunFrame3", "/GameAssets/HUD/sun 3.png")
    };
    private static final Image RING = LAYOUT.image("ringImage", "/GameAssets/HUD/rings.png");

    public static void render(GraphicsContext gc, GameViewport view, DaytimeHudState hud) {
        gc.save();
        if (HUD != null) {
            view.frame(gc, HUD, LAYOUT.number("frameLeftCap", 142), LAYOUT.number("frameRightCap", 282),
                    LAYOUT.number("frameTopCap", 120), LAYOUT.number("frameBottomCap", 90));
        } else {
            double width = LAYOUT.number("fallbackWidth", 280);
            double height = LAYOUT.number("fallbackHeight", 102);
            gc.setFill(Color.rgb(248, 248, 245, 0.9));
            gc.fillRect(view.right() - width, view.top(), width, height);
        }

        drawSunAnimation(gc, view, hud.animationSeconds());

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("chapterFontSize", 22)));
        gc.fillText(hud.chapter(), view.right() - LAYOUT.number("chapterRight", 250),
                view.top() + LAYOUT.number("chapterTop", 42));

        gc.setFill(Color.rgb(40, 40, 40));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("phaseFontSize", 16)));
        gc.fillText(hud.phase(), view.right() - LAYOUT.number("phaseRight", 230),
                view.top() + LAYOUT.number("phaseTop", 65));
        gc.restore();

        drawMusicAnimation(gc, view, hud);
    }

    private static void drawSunAnimation(GraphicsContext gc, GameViewport view, double seconds) {
        if (RING != null) {
            double width = LAYOUT.number("ringWidth", 170);
            double height = width * RING.getHeight() / RING.getWidth();
            gc.save();
            gc.translate(view.right() - LAYOUT.number("ringCenterRight", 30),
                    view.top() + LAYOUT.number("ringCenterTop", 60));
            gc.rotate((seconds * LAYOUT.number("ringDegreesPerSecond", 48)) % 360);
            gc.drawImage(RING, -width / 2, -height / 2, width, height);
            gc.restore();
        }

        int frame = Math.floorMod((int) (seconds * LAYOUT.number("sunFramesPerSecond", 3)), SUN_FRAMES.length);
        Image sun = SUN_FRAMES[frame];
        if (sun != null) {
            double width = LAYOUT.number("sunWidth", 64);
            double height = width * sun.getHeight() / sun.getWidth();
            gc.drawImage(sun, view.right() - LAYOUT.number("sunCenterRight", 43) - width / 2,
                    view.top() + LAYOUT.number("sunCenterTop", 57) - height / 2, width, height);
        }
    }

    private static void drawMusicAnimation(GraphicsContext gc, GameViewport view, DaytimeHudState hud) {
        String track = hud.nowPlaying();
        if (track == null || track.isBlank()) return;

        String title = track.replace(".mp3", "");
        double x = view.left() + LAYOUT.number("musicLeft", 55);
        double width = view.right() - LAYOUT.number("musicRight", 0) - x;
        double height = LAYOUT.number("musicHeight", 32);
        double y = view.bottom() - LAYOUT.number("musicBottom", 0) - height;
        if (width <= 0 || height <= 0) return;

        gc.save();
        gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("musicFontSize", 26)));
        double gap = Math.max(0, LAYOUT.number("musicGap", 80));
        double step = Math.max(1, CanvasText.bounds(gc, title).getWidth() + gap);
        double offset = (hud.animationSeconds() * LAYOUT.number("musicSpeed", 45)) % step;

        gc.setFill(Color.rgb(0, 0, 0, 0.5));
        gc.fillRect(x, y, width, height);
        gc.beginPath();
        gc.rect(x, y, width, height);
        gc.clip();

        if (!title.isBlank()) {
            gc.setFill(Color.WHITE);
            double baseline = y + LAYOUT.number("musicBaseline", 22);
            for (double textX = x - offset; textX < x + width; textX += step) {
                gc.fillText(title, textX, baseline);
            }
        }
        gc.restore();
    }
}
