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
    private static final HudLayout UI = HudLayout.section("caseFile");
    private static final double LIST_LEFT = UI.number("listLeft", 32);
    private static final double LIST_PITCH = Math.max(1, UI.number("listRowPitch", 72));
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
            double span = strip ? v.width() - LIST_LEFT - UI.number("stripRightInset", 32)
                    : Math.min(UI.number("listMaxWidth", 375), v.width() * UI.number("listWidthRatio", .32));
            int visible = strip ? Math.max(1, (int) UI.number("stripItems", 3))
                    : Math.max(1, (int) ((v.height() - UI.number("listReservedHeight", 190)) / LIST_PITCH));
            int count = Math.min(total, visible);
            int first = Math.max(0, Math.min(total - count, selected - count / 2));
            return new ListLayout(strip, first, count, span, strip ? span / Math.max(1, count) : LIST_PITCH);
        }
        Box slot(int i) {
            return strip ? new Box(LIST_LEFT + i * pitch, UI.number("stripTop", 108),
                    pitch - UI.number("stripItemGap", 5), UI.number("stripItemHeight", 56))
                    : new Box(LIST_LEFT, UI.number("listTop", 116) + i * pitch,
                    span, UI.number("listRowHeight", 64));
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
        double backgroundTop = w * UI.number("backgroundTopRatio", .46);
        double backgroundBottom = w * UI.number("backgroundBottomRatio", .23);
        gc.fillPolygon(new double[]{backgroundTop, w, w, backgroundBottom}, new double[]{0, 0, h, h}, 4);
        gc.setStroke(Color.rgb(220, 180, 214, .10));
        double stripeGap = Math.max(1, UI.number("backgroundStripeGap", 38));
        for (double x = 0; x < w + h; x += stripeGap) gc.strokeLine(x, 0, x - h, h);
        double headerTopWidth = Math.min(UI.number("headerMaxWidth", 530), w * UI.number("headerWidthRatio", .62));
        double headerBottomWidth = Math.min(UI.number("headerBottomMaxWidth", 490), w * UI.number("headerBottomWidthRatio", .57));
        double headerHeight = UI.number("headerHeight", 87);
        gc.setFill(AMBER);
        gc.fillPolygon(new double[]{0, headerTopWidth, headerBottomWidth, 0},
                new double[]{0, 0, headerHeight, headerHeight}, 4);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Impact", FontWeight.BOLD, FontPosture.ITALIC, 50));
        gc.fillText("TRUTH BULLETS", UI.number("titleX", 29), UI.number("titleY", 63));
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 23));
        gc.setFill(IVORY);
        gc.fillText(String.format("%02d  /  %02d", index + 1, entries.size()),
                w - UI.number("counterRightInset", 147), UI.number("counterY", 57));
        for (int i = 0; i < layout.count(); i++) {
            int item = layout.first() + i;
            TruthBullet exhibit = entries.get(item);
            drawSlot(gc, layout.slot(i), exhibit, item == index);
        }
        double left = layout.strip() ? UI.number("stripDetailLeft", 32)
                : LIST_LEFT + layout.span() + UI.number("detailListGap", 26);
        double top = layout.strip() ? UI.number("stripDetailTop", 185) : UI.number("detailTop", 111);
        Box detail = new Box(left, top, w - left - UI.number("detailRightInset", 32),
                h - top - UI.number("detailBottomInset", 80));
        drawExhibit(gc, detail, selected, slide);

        double footerHeight = UI.number("footerHeight", 54);
        double footerY = h - UI.number("footerBaselineInset", 21);
        gc.setFill(IVORY);
        gc.fillRect(0, h - footerHeight, w, footerHeight);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        gc.fillText("←  →   Browse", UI.number("browseHintX", 32), footerY);
        boolean equip = trial.canEquipInspectedBullet();
        if (!equip) {
            gc.fillText("Unavailable in this debate", UI.number("unavailableHintX", 195), footerY);
        }
        gc.fillText(equip ? "ENTER   Equip & return" : "ENTER   Return", w - UI.number("equipHintRightInset", 226), footerY);
        gc.restore();
    }

    private static void drawSlot(GraphicsContext gc, Box b, TruthBullet item, boolean active) {
        gc.setFill(active ? AMBER : PANEL);
        double corner = UI.number("slotCornerCut", 9);
        gc.fillPolygon(new double[]{b.x(), b.x() + b.w(), b.x() + b.w() - corner, b.x()},
                new double[]{b.y(), b.y(), b.y() + b.h(), b.y() + b.h()}, 4);
        gc.setFill(active ? BLACK : Color.web("#807188"));
        gc.fillRect(b.x(), b.y() + 4, 4, b.h() - 8);
        Image image = image(item);
        if (image != null) {
            double top = UI.number("slotIconPaddingY", 9);
            fitImage(gc, image, new Box(b.x() + UI.number("slotIconX", 11), b.y() + top,
                    UI.number("slotIconWidth", 48), b.h() - 2 * top));
        }
        gc.setFill(active ? BLACK : IVORY);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        double textX = UI.number("slotTextX", 70);
        gc.fillText(item.getTitle(), b.x() + textX, b.y() + b.h() / 2 + UI.number("slotTextBaselineOffset", 6),
                b.w() - textX - UI.number("slotTextRightInset", 15));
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
        double textPadding = UI.number("detailTextPadding", 18);
        gc.fillText(item.getTitle(), x + textPadding + slide, y + UI.number("detailTitleY", 40), w - 2 * textPadding);
        double captionH = Math.min(UI.number("captionMaxHeight", 102),
                Math.max(UI.number("captionMinHeight", 79), h * UI.number("captionHeightRatio", .21)));
        double artPadding = UI.number("artPanelPadding", 16);
        double artTop = UI.number("artPanelTop", 52);
        Box art = new Box(x + artPadding, y + artTop, w - 2 * artPadding,
                h - captionH - artTop - UI.number("artPanelBottomGap", 9));
        gc.setFill(Color.web("#100e17"));
        gc.fillRect(art.x(), art.y(), art.w(), art.h());
        Image image = image(item);
        if (image != null) {
            double paddingX = UI.number("artImagePaddingX", 8);
            double paddingY = UI.number("artImagePaddingY", 5);
            fitImage(gc, image, new Box(art.x() + paddingX + slide / 2, art.y() + paddingY,
                    art.w() - 2 * paddingX, art.h() - 2 * paddingY));
        }
        gc.setFill(IVORY);
        double captionY = y + h - captionH;
        gc.fillRect(x, captionY, w, captionH);
        gc.setFill(BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        CanvasText.wrap(gc, item.getDescription(), x + textPadding, captionY + UI.number("captionBaselineY", 31),
                w - 2 * textPadding, UI.number("captionLineHeight", 23));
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
