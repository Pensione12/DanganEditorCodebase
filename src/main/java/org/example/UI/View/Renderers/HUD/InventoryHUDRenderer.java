package org.example.UI.View.Renderers.HUD;

import javafx.geometry.VPos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Transform;
import org.example.Inventory.InventoryItem;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.Box;
import org.example.UI.View.Renderers.HUD.Records.InventoryLayout;

import java.util.List;

import static org.example.UI.View.Renderers.HUD.InventoryBackdrop.*;
import static org.example.UI.View.Renderers.HUD.Records.InventoryLayout.COLUMNS;
import static org.example.UI.View.Renderers.HUD.Records.InventoryLayout.PAGE_SIZE;

/** Inventory and gift picker share their artwork, but keep independent selections. */
public final class InventoryHUDRenderer {
    private static final HudLayout UI = HudLayout.section("inventory");
    private static final double DESCRIPTION_HEIGHT = Math.max(1, UI.number("descriptionHeight", 93));
    private static final Color TILE = Color.web("#313447");
    private static final Color BORDER = Color.web("#57596c");
    private static final Color MUTED = Color.web("#b7bfd3");
    private static final Font TITLE = Font.font("Impact", 66);
    private static final Font ITEM = Font.font("Impact", 38);
    private static final Font TWO_LINE_ITEM = Font.font("Impact", 23);
    private static final Font LABEL = Font.font("Arial", FontWeight.BOLD, 14);
    private static final Font SMALL = Font.font("Consolas", FontWeight.BOLD, 13);
    private static final Font DIGITS = Font.font("Consolas", FontWeight.BOLD, 19);
    private static final Font BODY = Font.font("Arial", 18);

    private final InventoryArtwork artwork = new InventoryArtwork();
    private int selected;
    private double descriptionScroll;
    private double descriptionWidth;
    private double descriptionScale;
    private InventoryItem describedItem;
    private Image descriptionImage;
    private int titleBreak = -1;
    private long changedAt;
    private double pointerX = Double.NaN, pointerY = Double.NaN;

    public void pointAt(double x, double y) {
        pointerX = x;
        pointerY = y;
    }

    private boolean hovered(Box box) {
        return box.contains(pointerX, pointerY);
    }

    public void move(List<InventoryItem> items, int columns, int rows) {
        sync(items);
        if (items.isEmpty()) return;
        int row = Math.clamp(selected / COLUMNS + rows, 0, (items.size() - 1) / COLUMNS);
        int col = Math.clamp(selected % COLUMNS + columns, 0, COLUMNS - 1);
        select(Math.min(items.size() - 1, row * COLUMNS + col));
    }

    public void changePage(List<InventoryItem> items, int direction) {
        sync(items);
        if (items.isEmpty()) return;
        int page = Math.clamp(selected / PAGE_SIZE + direction, 0, (items.size() - 1) / PAGE_SIZE);
        select(Math.min(items.size() - 1, page * PAGE_SIZE + selected % PAGE_SIZE));
    }

    public InventoryItem selectedItem(List<InventoryItem> items) {
        sync(items);
        return items.isEmpty() ? null : items.get(selected);
    }

    /** Only an occupied slot may return true, since a double click can consume a gift. */
    public boolean selectAt(GameViewport view, List<InventoryItem> items, double x, double y) {
        sync(items);
        InventoryLayout layout = InventoryLayout.fit(view);
        int start = selected / PAGE_SIZE * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE && start + i < items.size(); i++) {
            if (layout.slot(i).contains(x, y)) {
                select(start + i);
                return true;
            }
        }
        if (layout.pageButton(-1).contains(x, y)) changePage(items, -1);
        if (layout.pageButton(1).contains(x, y)) changePage(items, 1);
        return false;
    }

    public void scroll(GameViewport view, List<InventoryItem> items, double x, double y, double delta) {
        var layout = InventoryLayout.fit(view);
        boolean overDetails = layout.stacked() ? y > layout.pageY() + 33 : x >= layout.detailX();
        if (overDetails && maxScroll() > 0) {
            scrollDescriptionBy(-delta);
        } else if (delta != 0) {
            move(items, 0, delta < 0 ? 1 : -1);
        }
    }

    public void scrollDescription(int pages) {
        scrollDescriptionBy(pages * Math.max(1, DESCRIPTION_HEIGHT - UI.number("descriptionPageOverlap", 22)));
    }

    private double maxScroll() {
        return descriptionImage == null ? 0 : Math.max(0, descriptionImage.getHeight() / descriptionScale - DESCRIPTION_HEIGHT);
    }

    private void scrollDescriptionBy(double distance) {
        descriptionScroll = Math.clamp(descriptionScroll + distance, 0, maxScroll());
    }

    private void select(int index) {
        if (index == selected) return;
        selected = index;
        descriptionScroll = 0;
        changedAt = System.nanoTime();
    }

    private void sync(List<InventoryItem> items) {
        select(Math.min(selected, Math.max(0, items.size() - 1)));
    }

    public void render(GraphicsContext gc, GameViewport view, List<InventoryItem> items) {
        render(gc, view, items, false);
    }

    public void renderGifts(GraphicsContext gc, GameViewport view, List<InventoryItem> items) {
        render(gc, view, items, true);
    }

    private void render(GraphicsContext g, GameViewport view, List<InventoryItem> items, boolean gifts) {
        InventoryItem item = selectedItem(items);
        InventoryLayout l = InventoryLayout.fit(view);
        long now = System.nanoTime();
        double seconds = now / 1e9;
        g.save();
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.BASELINE);
        g.setImageSmoothing(true);
        InventoryBackdrop.draw(g, view, l, seconds);
        header(g, view, l, items.size(), gifts);
        grid(g, l, items, seconds);
        double pop = Math.pow(1 - Math.clamp((now - changedAt) / 180_000_000.0, 0, 1), 2);
        details(g, view, l, item, gifts, seconds, pop);
        g.restore();
    }

    private static void header(GraphicsContext g, GameViewport view, InventoryLayout l, int size, boolean gifts) {
        double x = l.x(), y = l.y();
        g.setFill(YELLOW);
        for (int i = 0; i < 3; i++) slash(g, x + 3 + i * 8, y + 15, 5, 12, 4);
        g.setFont(SMALL);
        g.setFill(PAPER);
        g.fillText("E - H A N D B O O K", x + 34, y + 26);
        if (gifts) {
            g.setFill(BORDER);
            g.fillRect(x + 185, y + 20, l.gridWidth() - 185, 2);
        } else {
            g.setFill(YELLOW);
            g.fillText("R   CARDS    /    B   LOG", x + 185, y + 26, l.gridWidth() - 185);
        }

        g.save();
        g.translate(x, y + 96);
        g.rotate(-2);
        double width = Math.min(l.gridWidth(), 464) - 35;
        g.setFill(PINK);
        slash(g, view.left() - x - 20, -44, x - view.left() + width + 20, 54, 18);
        for (int i = 0; i < 3; i++) slash(g, width + 7 + i * 12, -44, 7, 54, 18);
        g.transform(1, 0, -.18, 1, 0, 0);
        g.setFont(TITLE);
        String title = gifts ? "CHOOSE A GIFT" : "INVENTORY";
        g.setLineWidth(4);
        g.setStroke(INK);
        g.strokeText(title, 2, 4, width - 18);
        g.setFill(INK);
        g.fillText(title, 2, 4, width - 18);
        g.setFill(PAPER);
        g.fillText(title, -2, 0, width - 18);
        g.restore();

        double right = l.x() + l.w();
        g.setFill(INK);
        slash(g, right - 133, y + 16, view.right() - right + 153, 35, 14);
        g.setFill(PAPER);
        g.setFont(LABEL);
        g.fillText(gifts ? "GIFTS" : "ITEMS", right - 105, y + 39);
        g.setTextAlign(TextAlignment.RIGHT);
        g.setFont(DIGITS);
        g.setFill(YELLOW);
        g.fillText(number(size), right - 2, y + 40, 50);
        g.setTextAlign(TextAlignment.LEFT);
    }

    private void grid(GraphicsContext g, InventoryLayout l, List<InventoryItem> items, double seconds) {
        int first = selected / PAGE_SIZE * PAGE_SIZE;
        for (int slot = 0; slot < PAGE_SIZE; slot++) {
            int index = first + slot;
            Box b = l.slot(slot);
            double x = b.x(), y = b.y(), w = b.w(), h = b.h();
            boolean present = index < items.size(), active = present && index == selected;
            boolean over = present && hovered(b);
            if (active) {
                tile(g, b, 5, INK);
                tile(g, b, 3.5 + Math.sin(seconds * 5), PINK);
                tile(g, b, 0, INK);
            } else {
                tile(g, b, 0, over ? AQUA : present ? BORDER : TILE);
            }
            tile(g, b, active || over ? -2.5 : -1.5, active ? YELLOW : present ? TILE : INK);
            if (!present) {
                g.setFill(TILE);
                g.fillRect(x + w / 2 - 7, y + h / 2 - 1, 14, 2);
                g.fillRect(x + w / 2 - 1, y + h / 2 - 7, 2, 14);
                continue;
            }
            g.setFill(active ? INK : MUTED);
            g.setFont(SMALL);
            g.fillText(number(index + 1), x + 6, y + 14);
            double side = Math.min(w, h) - (active ? 14 : 21);
            artwork.draw(g, items.get(index), x + w / 2, y + h / 2 + 4, side);
            if (active) {
                g.setFill(INK);
                g.fillPolygon(new double[]{x - 14, x + 10, x - 14},
                        new double[]{y + h / 2 - 16, y + h / 2, y + h / 2 + 16}, 3);
                g.setFill(PAPER);
                g.fillPolygon(new double[]{x - 12, x + 5, x - 12},
                        new double[]{y + h / 2 - 11, y + h / 2, y + h / 2 + 11}, 3);
            }
        }
        if (items.isEmpty()) return;
        int page = first / PAGE_SIZE + 1, pages = (items.size() - 1) / PAGE_SIZE + 1;
        double cx = l.x() + l.gridWidth() / 2;
        g.setTextAlign(TextAlignment.CENTER);
        g.setFont(DIGITS);
        g.setFill(PAPER);
        g.fillText("PAGE " + number(page) + " / " + number(pages), cx, l.pageY() + 6, 125);
        if (pages > 1) {
            pageButton(g, l.pageButton(-1), -1, page > 1);
            pageButton(g, l.pageButton(1), 1, page < pages);
        }
        g.setTextAlign(TextAlignment.LEFT);
    }

    private void pageButton(GraphicsContext g, Box b, int direction, boolean enabled) {
        double x = b.x() + b.w() / 2, y = b.y() + b.h() / 2;
        g.setFill(!enabled ? BORDER : hovered(b) ? YELLOW : AQUA);
        double tip = x + direction * 24;
        g.fillPolygon(new double[]{tip, tip - direction * 11, tip - direction * 11},
                new double[]{y, y - 8, y + 8}, 3);
        key(g, x - 14 - direction * 6, y, 28, direction < 0 ? "Q" : "E");
    }

    private void details(GraphicsContext g, GameViewport v, InventoryLayout l, InventoryItem item,
                         boolean gifts, double seconds, double pop) {
        double x = l.detailX(), w = l.detailWidth();
        double cy = l.artY() + 3 * Math.sin(seconds * 2.5);
        g.save();
        g.translate(l.artX(), cy);
        g.rotate(-7 + 11 * pop);
        artwork.draw(g, item, 0, 0, (l.stacked() ? 187 : 214) + 16 * pop);
        g.restore();
        if (item == null) {
            describedItem = null;
            descriptionImage = null;
            titleBreak = -1;
        }

        // The illustration and name move on selection. Keep the text block still for reading.
        double top = l.detailY();
        g.setFill(INK);
        g.fillRect(x + 5, top + 8, w, 169);
        g.setFill(PAPER);
        g.fillRect(x, top, w, 172);
        g.save();
        g.translate(x - 6, top + 10);
        g.rotate(-1.6);
        g.setFill(PINK);
        slash(g, -3, -9, w + 23, 58, 12);
        g.setFill(INK);
        slash(g, -6, -14, w + 22, 57, 12);
        if (item != null) {
            g.setFill(YELLOW);
            slash(g, 9, -38, 89, 26, 7);
            g.setFill(INK);
            g.setFont(LABEL);
            g.fillText("No. " + number(selected + 1), 26, -19, 65);
            slash(g, 100, -38, 106, 26, 7);
            g.setFill(AQUA);
            g.fillText(item.type().name(), 118, -19, 77);
        }
        g.setFont(ITEM);
        g.setFill(PAPER);
        String title = item == null ? (gifts ? "No gifts available" : "Inventory empty") : name(item);
        if (item != null && (item != describedItem || w - 32 != descriptionWidth)) {
            titleBreak = CanvasText.bounds(g, title).getWidth() > 1.4 * (w - 26) ? splitTitle(title) : -1;
        }
        double tx = 18 + pop * 9;
        if (titleBreak > 0) {
            g.setFont(TWO_LINE_ITEM);
            g.fillText(title.substring(0, titleBreak), tx, 11, w - 26);
            g.fillText(title.substring(titleBreak + 1), tx, 36, w - 26);
        } else {
            g.fillText(title, tx, 28, w - 26);
        }
        g.restore();

        if (item == null) {
            g.setFill(INK);
            g.setFont(BODY);
            g.fillText(gifts ? "You have no gifts to give." : "No items collected yet.", x + 17, top + 92, w - 34);
        } else {
            description(g, v, item, x + 16, top + 68, w - 32);
        }
    }

    private static int splitTitle(String title) {
        int mid = title.length() / 2;
        int left = title.lastIndexOf(' ', mid), right = title.indexOf(' ', mid);
        if (right < 0) return left;
        return left >= 0 && mid - left <= right - mid ? left : right;
    }

    private void description(GraphicsContext g, GameViewport v, InventoryItem item, double x, double y, double w) {
        // Rasterize wrapped text only when the item or viewport changes. Match the canvas pixel density.
        double scale = Math.max(1, v.scale());
        if (item != describedItem || w != descriptionWidth || scale != descriptionScale) {
            if (item != describedItem) descriptionScroll = 0;
            describedItem = item;
            descriptionWidth = w;
            descriptionScale = scale;
            Text text = new Text(description(item));
            text.setFont(BODY);
            text.setLineSpacing(2);
            text.setFill(INK);
            double available = w - 10;
            double natural = text.getLayoutBounds().getWidth();
            // Balance short captions so a single word doesn't spill onto the second line.
            boolean balance = natural > available && natural < available * 1.5 && !text.getText().contains("\n");
            text.setWrappingWidth(balance ? natural * .66 : available);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            params.setTransform(Transform.scale(scale, scale));
            descriptionImage = text.snapshot(params, null);
            descriptionScroll = Math.min(descriptionScroll, maxScroll());
        }
        double height = descriptionImage.getHeight() / scale;
        double visible = Math.min(DESCRIPTION_HEIGHT, height);
        double width = descriptionImage.getWidth();
        double dx = v.gameX(Math.round((x - v.left()) * v.scale()));
        double dy = v.gameY(Math.round((y - v.top()) * v.scale()));
        g.drawImage(descriptionImage, 0, Math.round(descriptionScroll * scale), width, visible * scale,
                dx, dy, width / scale, visible);
        if (height > visible) {
            g.setFill(MUTED);
            g.fillRect(x + w - 2, y, 4, visible);
            g.setFill(PINK);
            g.fillRect(x + w - 2, y + visible * descriptionScroll / height, 4, visible * visible / height);
        }
    }

    private static void key(GraphicsContext g, double x, double y, double width, String key) {
        g.fillRoundRect(x, y - 11.5, width, 23, 5, 5);
        g.save();
        g.setFill(INK);
        g.setFont(SMALL);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText(key, x + width / 2, y + 4.5, width - 8);
        g.restore();
    }

    private static void tile(GraphicsContext g, Box b, double outset, Paint color) {
        double left = b.x() - outset, top = b.y() - outset;
        double right = b.x() + b.w() + outset, bottom = b.y() + b.h() + outset;
        g.setFill(color);
        g.beginPath();
        g.moveTo(left, top);
        g.lineTo(right, top);
        g.lineTo(right, bottom - 10);
        g.lineTo(right - 10, bottom);
        g.lineTo(left, bottom);
        g.fill();
    }

    private static void slash(GraphicsContext g, double x, double y, double width, double height, double offset) {
        g.fillPolygon(new double[]{x + offset, x + width + offset, x + width, x},
                new double[]{y, y, y + height, y + height}, 4);
    }

    private static String number(int value) {
        return value < 10 ? "0" + value : Integer.toString(value);
    }

    private static String name(InventoryItem item) {
        return "key_dorm".equals(item.name()) ? "Dorm Key" : item.name();
    }

    private static String description(InventoryItem item) {
        if (!item.description().isBlank()) return item.description();
        return switch (item.type()) {
            case KEY -> "Use this key on the matching lock.";
            case EVIDENCE -> "Evidence collected while exploring.";
            case NOTE -> "A note collected while exploring.";
            case GIFT -> "A gift for Free Time.";
            case NORMAL -> "An item picked up while exploring.";
        };
    }

}
