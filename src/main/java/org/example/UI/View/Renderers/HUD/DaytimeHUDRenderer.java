package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.UI.View.GameView;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.DaytimeHudState;
import org.example.World.GameWorld;
import org.example.utils.GameMusic;
import org.example.utils.ImageLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/** Draws the exploration HUD over the map. */
public class DaytimeHUDRenderer {
    private static final Logger LOG = LoggerFactory.getLogger(DaytimeHUDRenderer.class);
    private static final Image HUD = ImageLoader.load("/GameAssets/HUD/daytime_transparent.png");
    private static final Image[] SUN_FRAMES = {
            ImageLoader.load("/GameAssets/HUD/sun 1.png"),
            ImageLoader.load("/GameAssets/HUD/sun 2.png"),
            ImageLoader.load("/GameAssets/HUD/sun 3.png")
    };
    private static final Image RING = ImageLoader.load("/GameAssets/HUD/rings.png");

    public static void render(GraphicsContext gc, GameViewport view, DaytimeHudState hud) {
        view.frame(gc, HUD, 142, 282, 120, 90);
        gc.save();
        gc.translate(-view.left(), view.top());
        drawSunAnimation(gc, hud.animationSeconds());

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(hud.chapter(), 550, 42);

        gc.setFill(Color.rgb(40, 40, 40));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText(hud.phase(), 570, 65);
        gc.restore();

        drawMusicAnimation(gc, view, hud);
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

    private static void drawMusicAnimation(GraphicsContext gc, GameViewport port, DaytimeHudState hud) {
        // заблоковане поки на .mp3 якщо щось інше то поламається потім змінити ок
        String track = hud.nowPlaying();
        if (track == null || track.isBlank()) {
            return;
        }

        String title = track.replace(".mp3", "");
        double x = port.left() + 55;
        double y = port.bottom() - 32;
        double width = port.right() - port.left() - 55;
        double height = 32;
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 26));

        double step = CanvasText.bounds(gc, title).getWidth() + 80;
        double offset = (hud.animationSeconds() * 45) % step;

        gc.save();

        gc.setFill(Color.rgb(0,0,0,0.5));
        gc.fillRect(x, y, width, height);

        gc.beginPath();
        gc.rect(x,y, width, height);
        gc.clip();

        gc.setFill(Color.WHITE);

        for (double textX = x - offset; textX < x + width; textX += step) {
            gc.fillText(title, textX, y + 22);
        }

        gc.restore();
    }
}

