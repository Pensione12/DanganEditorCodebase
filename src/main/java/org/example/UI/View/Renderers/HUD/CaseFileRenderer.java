package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import org.example.Trial.TrialManager;
import org.example.Trial.TruthBullet;
import org.example.UI.View.GameViewport;
import org.example.utils.ImageLoader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Full-window exhibit viewer. The list uses the same geometry for drawing and pointing. */
public final class CaseFileRenderer {
    private static final Color BLACK = Color.web("#181421"), PANEL = Color.web("#2d2433");
    private static final Color IVORY = Color.web("#fff7df"), AMBER = Color.web("#ffcf49"), PINK = Color.web("#ff4f96");
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static TruthBullet previous;
    private static long selectedAt;

    private CaseFileRenderer() {}

    private record Box(double x, double y, double w, double h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private record ListLayout(boolean strip, int first, int count, double span, double pitch) {
        static ListLayout fit(GameViewport v, int selected, int total) {
            boolean strip = v.height() >= v.width();
            double span = strip ? v.width() - 64 : Math.min(375, v.width() * .32);
            int count = Math.min(total, strip ? 3 : Math.max(1, (int)((v.height() - 190) / 72)));
            int first = Math.max(0, Math.min(total - count, selected - count / 2));
            return new ListLayout(strip, first, count, span, strip ? span / count : 72);
        }
        Box slot(int i) {
            return strip ? new Box(32 + i * pitch, 108, pitch - 5, 56)
                    : new Box(32, 116 + i * pitch, span, 64);
        }
    }

    public static void selectAt(GameViewport view, TrialManager trial, double gameX, double gameY) {
        List<TruthBullet> entries = trial.getAllTruthBullets();
        if (entries.isEmpty()) return;
        ListLayout layout = ListLayout.fit(view, entries.indexOf(trial.getInspectedTruthBullet()), entries.size());
        for (int i = 0; i < layout.count(); i++) {
            if (layout.slot(i).contains(gameX - view.left(), gameY - view.top())) {
                trial.selectEvidence(layout.first() + i);
                return;
            }
        }
    }

    static void render(GraphicsContext gc, GameViewport v, TrialManager trial) {
        TruthBullet selected = trial.getInspectedTruthBullet();
        if (selected == null) return;
        List<TruthBullet> entries = trial.getAllTruthBullets();
        int index = entries.indexOf(selected);
        ListLayout layout = ListLayout.fit(v, index, entries.size());
        long now = System.nanoTime();
        if (previous != selected) {
            previous = selected;
            selectedAt = now;
        }
        double slide = 15 * Math.pow(Math.max(0, 1 - (now - selectedAt) / 180_000_000.0), 2);
        double w = v.width(), h = v.height();

        gc.save();
        gc.translate(v.left(), v.top());
        gc.setFill(BLACK);
        gc.fillRect(0, 0, w, h);
        gc.setFill(Color.web("#251d2c"));
        gc.fillPolygon(new double[]{w * .46, w, w, w * .23}, new double[]{0, 0, h, h}, 4);
        gc.setStroke(Color.rgb(220, 180, 214, .10));
        for (double x = 0; x < w + h; x += 38) gc.strokeLine(x, 0, x - h, h);
        gc.setFill(AMBER);
        gc.fillPolygon(new double[]{0, Math.min(530, w * .62), Math.min(490, w * .57), 0},
                new double[]{0, 0, 87, 87}, 4);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Impact", FontWeight.BOLD, FontPosture.ITALIC, 50));
        gc.fillText("TRUTH BULLETS", 29, 63);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 23));
        gc.setFill(IVORY);
        gc.fillText(String.format("%02d  /  %02d", index + 1, entries.size()), w - 147, 57);
        for (int i = 0; i < layout.count(); i++) {
            int item = layout.first() + i;
            TruthBullet exhibit = entries.get(item);
            drawSlot(gc, layout.slot(i), exhibit, item == index);
        }
        double left = layout.strip() ? 32 : 58 + layout.span();
        double top = layout.strip() ? 185 : 111;
        Box detail = new Box(left, top, w - left - 32, h - top - 80);
        drawExhibit(gc, detail, selected, slide);
        gc.setFill(IVORY);
        gc.fillRect(0, h - 54, w, 54);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        gc.fillText("←  →   Browse", 32, h - 21);
        if (!trial.canEquipInspectedBullet()) {
            gc.fillText("Unavailable in this debate", 195, h - 21);
        }
        gc.fillText(trial.canEquipInspectedBullet() ? "ENTER   Equip & return" : "ENTER   Return", w - 226, h - 21);
        gc.restore();
    }

    private static void drawSlot(GraphicsContext gc, Box b, TruthBullet item, boolean active) {
        gc.setFill(active ? AMBER : PANEL);
        gc.fillPolygon(new double[]{b.x(), b.x() + b.w(), b.x() + b.w() - 9, b.x()},
                new double[]{b.y(), b.y(), b.y() + b.h(), b.y() + b.h()}, 4);
        gc.setFill(active ? BLACK : Color.web("#807188"));
        gc.fillRect(b.x(), b.y() + 4, 4, b.h() - 8);
        Image image = image(item);
        if (image != null) fitImage(gc, image, new Box(b.x() + 11, b.y() + 9, 48, b.h() - 18));
        gc.setFill(active ? BLACK : IVORY);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.fillText(item.getTitle(), b.x() + 70, b.y() + b.h() / 2 + 6, b.w() - 85);
    }

    private static void drawExhibit(GraphicsContext gc, Box box, TruthBullet item, double slide) {
        double x = box.x(), y = box.y(), w = box.w(), h = box.h();
        gc.save();
        gc.beginPath();
        gc.rect(x, y, w, h);
        gc.clip();
        gc.setFill(PANEL);
        gc.fillRect(x, y, w, h);
        gc.setFill(AMBER);
        gc.fillRect(x, y, w, 4);
        gc.setFill(IVORY);
        gc.setFont(Font.font("Impact", FontWeight.BOLD, 31));
        gc.fillText(item.getTitle(), x + 18 + slide, y + 40, w - 36);
        double captionH = Math.min(102, Math.max(79, h * .21));
        Box art = new Box(x + 16, y + 52, w - 32, h - captionH - 61);
        gc.setFill(Color.web("#100e17"));
        gc.fillRect(art.x(), art.y(), art.w(), art.h());
        Image image = image(item);
        if (image != null) {
            fitImage(gc, image, new Box(art.x() + 8 + slide / 2, art.y() + 5, art.w() - 16, art.h() - 10));
        }
        gc.setFill(IVORY);
        gc.fillRect(x, y + h - captionH, w, captionH);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        CanvasText.wrap(gc, item.getDescription(), x + 18, y + h - captionH + 31, w - 36, 23);
        gc.restore();
    }

    private static Image image(TruthBullet item) {
        return item.getImage() == null ? null : IMAGES.computeIfAbsent(item.getImage(), ImageLoader::load);
    }

    private static void fitImage(GraphicsContext gc, Image image, Box b) {
        double scale = Math.min(b.w() / image.getWidth(), b.h() / image.getHeight());
        double w = image.getWidth() * scale, h = image.getHeight() * scale;
        gc.setImageSmoothing(image.getWidth() > 48);
        gc.drawImage(image, b.x() + (b.w() - w) / 2, b.y() + (b.h() - h) / 2, w, h);
    }
}
