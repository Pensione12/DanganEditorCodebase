package org.example.UI.View.Renderers.HUD;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.example.Map.Objects.Item;
import org.example.UI.View.GameViewport;
import org.example.utils.ImageLoader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Canvas menu. Selection belongs to the current view, independent of saved items. */
public final class InventoryHUDRenderer {
    private static final int COLUMNS = 3;
    private static final int ROWS = 4;
    private static final double GAP = 10;
    private static final double DESCRIPTION_HEIGHT = 156;
    private static final Color INK = Color.web("#14111d");
    private static final Color PAPER = Color.web("#f5ecf2");
    private static final Color MUTED = Color.web("#beb0c6");
    private static final Color PINK = Color.web("#ff4da6");
    private static final Color MINT = Color.web("#abf2db");
    private static final Font TITLE = Font.font("Barlow Condensed", FontWeight.BOLD, 36);
    private static final Font LABEL = Font.font("Arial", FontWeight.BOLD, 15);
    private static final Font BODY = Font.font("Arial", 18);

    private final Map<String, Image> images = new HashMap<>();
    private int selected;
    private int firstRow;
    private double descriptionScroll;
    private double descriptionWidth;
    private Item describedItem;
    private Image descriptionImage;

    private record Layout(double x, double y, double w, double h, double gridWidth, double cellWidth) {
        static Layout fit(GameViewport view) {
            double w = Math.min(view.width() - 54, 1120);
            double h = 530;
            double grid = (w - 83) * .51;
            return new Layout(400 - w / 2, 300 - h / 2, w, h, grid, (grid - 2 * GAP) / COLUMNS);
        }

        double gridX() { return x + 24; }
        double gridY() { return y + 89; }
        double detailX() { return gridX() + gridWidth + 35; }
        double detailWidth() { return x + w - 24 - detailX(); }
        double rowHeight() { return 88; }
    }

    public void move(List<Item> items, int columns, int rows) {
        sync(items);
        if (items.isEmpty()) return;
        int row = Math.clamp(selected / COLUMNS + rows, 0, (items.size() - 1) / COLUMNS);
        int col = Math.clamp(selected % COLUMNS + columns, 0, COLUMNS - 1);
        select(Math.min(items.size() - 1, row * COLUMNS + col));
        sync(items);
    }

    public void selectAt(GameViewport view, List<Item> items, double x, double y) {
        sync(items);
        Layout layout = Layout.fit(view);
        double dx = x - layout.gridX(), dy = y - layout.gridY();
        if (dx < 0 || dy < 0) return;
        int col = (int) (dx / (layout.cellWidth + GAP));
        int row = (int) (dy / layout.rowHeight());
        int index = (firstRow + row) * COLUMNS + col;
        if (col < COLUMNS && row < ROWS && index < items.size()
                && dx % (layout.cellWidth + GAP) < layout.cellWidth && dy % layout.rowHeight() < layout.rowHeight() - GAP) {
            select(index);
        }
    }

    public void scroll(GameViewport view, List<Item> items, double x, double delta) {
        if (x >= Layout.fit(view).detailX() && descriptionImage != null) {
            descriptionScroll = Math.clamp(descriptionScroll - delta, 0,
                    Math.max(0, descriptionImage.getHeight() - DESCRIPTION_HEIGHT));
        } else {
            move(items, 0, delta < 0 ? 1 : -1);
        }
    }

    private void select(int index) {
        if (index != selected) descriptionScroll = 0;
        selected = index;
    }

    private void sync(List<Item> items) {
        select(Math.min(selected, Math.max(0, items.size() - 1)));
        int selectedRow = selected / COLUMNS;
        int totalRows = (items.size() + COLUMNS - 1) / COLUMNS;
        firstRow = Math.clamp(firstRow, 0, Math.max(0, totalRows - ROWS));
        if (selectedRow < firstRow) firstRow = selectedRow;
        if (selectedRow >= firstRow + ROWS) firstRow = selectedRow - ROWS + 1;
    }

    public void render(GraphicsContext gc, GameViewport view, List<Item> items) {
        sync(items);
        Layout l = Layout.fit(view);
        gc.save();
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#100b18", .88));
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        gc.setFill(INK);
        gc.fillPolygon(new double[]{l.x, l.x + l.w, l.x + l.w, l.x + l.w - 24, l.x},
                new double[]{l.y, l.y, l.y + l.h - 24, l.y + l.h, l.y + l.h}, 5);
        gc.setFill(Color.web("#2b2035"));
        gc.fillPolygon(new double[]{l.x, l.x + l.w, l.x + l.w - 25, l.x},
                new double[]{l.y, l.y, l.y + 65, l.y + 65}, 4);
        gc.setFill(PINK);
        gc.fillRect(l.x, l.y, 6, 65);
        gc.setFill(PAPER);
        gc.setFont(TITLE);
        gc.fillText("INVENTORY", l.gridX(), l.y + 46);

        gc.setStroke(Color.web("#58445f"));
        gc.strokeLine(l.detailX() - 17, l.gridY(), l.detailX() - 17, l.y + l.h - 65);
        drawGrid(gc, l, items);
        if (items.isEmpty()) {
            describedItem = null;
            descriptionImage = null;
            gc.setFill(MUTED);
            gc.setFont(BODY);
            gc.fillText("No items collected.", l.detailX(), l.gridY() + 28);
        } else {
            drawDetails(gc, l, items.get(selected));
        }

        gc.setFont(LABEL);
        gc.setFill(MUTED);
        gc.fillText("Click / Arrows   Select     ·     Wheel   Scroll", l.gridX(), l.y + l.h - 23);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(MINT);
        gc.fillText("Tab / Esc   Close", l.x + l.w - 28, l.y + l.h - 23);
        gc.restore();
    }

    private void drawGrid(GraphicsContext gc, Layout l, List<Item> items) {
        for (int slot = 0; slot < COLUMNS * ROWS; slot++) {
            int index = firstRow * COLUMNS + slot;
            double x = l.gridX() + slot % COLUMNS * (l.cellWidth + GAP);
            double y = l.gridY() + slot / COLUMNS * l.rowHeight();
            double w = l.cellWidth, h = l.rowHeight() - GAP;
            boolean active = index == selected && index < items.size();
            gc.setFill(active ? Color.web("#4e264b") : Color.web("#241c2d"));
            gc.fillPolygon(new double[]{x, x + w, x + w, x + w - 10, x},
                    new double[]{y, y, y + h - 10, y + h, y + h}, 5);
            if (index >= items.size()) continue;
            Item item = items.get(index);
            if (active) {
                gc.setFill(PINK);
                gc.fillRect(x, y, 4, h);
                gc.fillRect(x, y, w, 2);
            }
            drawImage(gc, item, x + 9, y + 5, w - 18, 47);
            gc.setFill(PAPER);
            gc.setFont(LABEL);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(name(item), x + w / 2, y + h - 10, w - 15);
            gc.setTextAlign(TextAlignment.LEFT);
        }
        int totalRows = (items.size() + COLUMNS - 1) / COLUMNS;
        if (totalRows > ROWS) {
            double trackX = l.gridX() + l.gridWidth + 8, h = ROWS * l.rowHeight() - GAP;
            gc.setFill(Color.web("#32263b"));
            gc.fillRect(trackX, l.gridY(), 3, h);
            gc.setFill(PINK);
            gc.fillRect(trackX, l.gridY() + h * firstRow / totalRows, 3, h * ROWS / totalRows);
        }
    }

    private void drawDetails(GraphicsContext gc, Layout l, Item item) {
        double x = l.detailX(), y = l.gridY(), w = l.detailWidth();
        gc.setFill(MINT);
        gc.setFont(LABEL);
        gc.fillText(item.getType() == null ? "ITEM" : item.getType().name(), x, y + 16, w);
        gc.setFont(TITLE);
        gc.setFill(PAPER);
        gc.fillText(name(item), x, y + 50, w);
        gc.setFill(Color.web("#271e31"));
        gc.fillRect(x, y + 67, w, 114);
        drawImage(gc, item, x + 14, y + 75, w - 28, 98);
        gc.setFill(PINK);
        gc.fillRect(x, y + 196, 23, 2);
        gc.setFill(PAPER);
        gc.setFont(LABEL);
        gc.fillText("DESCRIPTION", x, y + 222);

        if (describedItem != item || descriptionWidth != w) {
            if (describedItem != item) descriptionScroll = 0;
            describedItem = item;
            descriptionWidth = w;
            Text text = new Text(description(item));
            text.setFont(BODY);
            text.setFill(MUTED);
            text.setWrappingWidth(w - 10);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            descriptionImage = text.snapshot(params, null);
            descriptionScroll = Math.min(descriptionScroll, Math.max(0, descriptionImage.getHeight() - DESCRIPTION_HEIGHT));
        }
        double height = Math.min(DESCRIPTION_HEIGHT, descriptionImage.getHeight());
        double dy = y + 235;
        gc.drawImage(descriptionImage, 0, descriptionScroll, descriptionImage.getWidth(), height,
                x, dy, descriptionImage.getWidth(), height);
        if (descriptionImage.getHeight() > DESCRIPTION_HEIGHT) {
            gc.setFill(MINT);
            gc.fillRect(x + w - 3, dy + height * descriptionScroll / descriptionImage.getHeight(),
                    3, height * height / descriptionImage.getHeight());
        }
    }

    private String name(Item item) {
        return item.getName() == null || item.getName().isBlank() ? "Unknown item" : item.getName();
    }

    private String description(Item item) {
        if (!item.getDescription().isBlank()) return item.getDescription();
        if (item.getType() == null) return "An item picked up while exploring.";
        return switch (item.getType()) {
            case KEY -> "Use this key on the matching lock.";
            case EVIDENCE -> "Evidence collected while exploring.";
            case NOTE -> "A note collected while exploring.";
            case NORMAL -> "An item picked up while exploring.";
        };
    }

    private void drawImage(GraphicsContext gc, Item item, double x, double y, double w, double h) {
        String path = item.getImage();
        if (path == null || path.isBlank()) return;
        Image image = images.computeIfAbsent(path, ImageLoader::load);
        if (image.getWidth() <= 1 && image.getHeight() <= 1) return;
        double scale = Math.min(w / image.getWidth(), h / image.getHeight());
        double width = image.getWidth() * scale, height = image.getHeight() * scale;
        gc.drawImage(image, x + (w - width) / 2, y + (h - height) / 2, width, height);
    }
}
