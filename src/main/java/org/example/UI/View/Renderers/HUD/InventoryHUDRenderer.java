package org.example.UI.View.Renderers.HUD;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.example.Inventory.InventoryItem;
import org.example.UI.View.GameViewport;
import org.example.utils.ImageLoader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Canvas menu. Selection belongs to the current view, independent of saved items. */
public final class InventoryHUDRenderer {
    private static final HudLayout UI = HudLayout.section("inventory");
    private static final int COLUMNS = Math.max(1, (int) UI.number("gridColumns", 3));
    private static final int ROWS = Math.max(1, (int) UI.number("gridRows", 4));
    private static final double GAP = Math.max(0, UI.number("cellGap", 10));
    private static final double ROW_HEIGHT = Math.max(GAP + 1, UI.number("rowHeight", 88));
    private static final double PANEL_PADDING = UI.number("panelPadding", 24);
    private static final double COLUMN_GAP = UI.number("columnGap", 35);
    private static final double DESCRIPTION_HEIGHT = Math.max(1, UI.number("descriptionHeight", 156));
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
    private InventoryItem describedItem;
    private Image descriptionImage;

    private record Layout(double x, double y, double w, double h, double gridWidth, double cellWidth) {
        static Layout fit(GameViewport view) {
            double w = Math.min(view.width() - UI.number("windowMarginX", 54), UI.number("panelMaxWidth", 1120));
            double h = UI.number("panelHeight", 530);
            double grid = (w - 2 * PANEL_PADDING - COLUMN_GAP) * UI.number("gridRatio", .51);
            double cell = Math.max(1, (grid - (COLUMNS - 1) * GAP) / COLUMNS);
            double centerX = UI.number("panelCenterX", 400);
            double centerY = UI.number("panelCenterY", 300);
            return new Layout(centerX - w / 2, centerY - h / 2, w, h, grid, cell);
        }

        double gridX() { return x + PANEL_PADDING; }
        double gridY() { return y + UI.number("contentTop", 89); }
        double detailX() { return gridX() + gridWidth + COLUMN_GAP; }
        double detailWidth() { return x + w - PANEL_PADDING - detailX(); }
    }

    public void move(List<InventoryItem> items, int columns, int rows) {
        sync(items);
        if (items.isEmpty()) return;
        int row = Math.clamp(selected / COLUMNS + rows, 0, (items.size() - 1) / COLUMNS);
        int col = Math.clamp(selected % COLUMNS + columns, 0, COLUMNS - 1);
        select(Math.min(items.size() - 1, row * COLUMNS + col));
        sync(items);
    }

    public void selectAt(GameViewport view, List<InventoryItem> items, double x, double y) {
        sync(items);
        Layout layout = Layout.fit(view);
        double dx = x - layout.gridX(), dy = y - layout.gridY();
        if (dx < 0 || dy < 0) return;
        int col = (int) (dx / (layout.cellWidth + GAP));
        int row = (int) (dy / ROW_HEIGHT);
        int index = (firstRow + row) * COLUMNS + col;
        if (col < COLUMNS && row < ROWS && index < items.size()
                && dx % (layout.cellWidth + GAP) < layout.cellWidth
                && dy % ROW_HEIGHT < ROW_HEIGHT - GAP) {
            select(index);
        }
    }

    public void scroll(GameViewport view, List<InventoryItem> items, double x, double delta) {
        if (x >= Layout.fit(view).detailX() && descriptionImage != null) {
            scrollDescriptionBy(-delta);
        } else {
            move(items, 0, delta < 0 ? 1 : -1);
        }
    }

    public void scrollDescription(int pages) {
        scrollDescriptionBy(pages * Math.max(1, DESCRIPTION_HEIGHT - UI.number("descriptionPageOverlap", 18)));
    }

    private void scrollDescriptionBy(double distance) {
        if (descriptionImage == null) return;
        descriptionScroll = Math.clamp(descriptionScroll + distance, 0,
                Math.max(0, descriptionImage.getHeight() - DESCRIPTION_HEIGHT));
    }

    private void select(int index) {
        if (index != selected) descriptionScroll = 0;
        selected = index;
    }

    private void sync(List<InventoryItem> items) {
        select(Math.min(selected, Math.max(0, items.size() - 1)));
        int selectedRow = selected / COLUMNS;
        int totalRows = (items.size() + COLUMNS - 1) / COLUMNS;
        firstRow = Math.clamp(firstRow, 0, Math.max(0, totalRows - ROWS));
        if (selectedRow < firstRow) firstRow = selectedRow;
        if (selectedRow >= firstRow + ROWS) firstRow = selectedRow - ROWS + 1;
    }

    public void render(GraphicsContext gc, GameViewport view, List<InventoryItem> items) {
        sync(items);
        Layout l = Layout.fit(view);
        gc.save();
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#100b18", .88));
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        double corner = UI.number("panelCornerCut", 24);
        double headerHeight = UI.number("headerHeight", 65);
        double headerCut = UI.number("headerCornerCut", 25);
        gc.setFill(INK);
        gc.fillPolygon(new double[]{l.x, l.x + l.w, l.x + l.w, l.x + l.w - corner, l.x},
                new double[]{l.y, l.y, l.y + l.h - corner, l.y + l.h, l.y + l.h}, 5);
        gc.setFill(Color.web("#2b2035"));
        gc.fillPolygon(new double[]{l.x, l.x + l.w, l.x + l.w - headerCut, l.x},
                new double[]{l.y, l.y, l.y + headerHeight, l.y + headerHeight}, 4);
        gc.setFill(PINK);
        gc.fillRect(l.x, l.y, UI.number("headerAccentWidth", 6), headerHeight);
        gc.setFill(PAPER);
        gc.setFont(TITLE);
        gc.fillText("INVENTORY", l.gridX(), l.y + UI.number("titleY", 46));

        double dividerX = l.detailX() - UI.number("dividerOffset", 17);
        gc.setStroke(Color.web("#58445f"));
        gc.strokeLine(dividerX, l.gridY(), dividerX, l.y + l.h - UI.number("footerHeight", 65));
        drawGrid(gc, l, items);
        if (items.isEmpty()) {
            describedItem = null;
            descriptionImage = null;
            gc.setFill(MUTED);
            gc.setFont(BODY);
            gc.fillText("No items collected.", l.detailX(), l.gridY() + UI.number("emptyMessageY", 28));
        } else {
            drawDetails(gc, l, items.get(selected));
        }

        double footerY = l.y + l.h - UI.number("footerBaselineInset", 23);
        gc.setFont(LABEL);
        gc.setFill(MUTED);
        gc.fillText("Click / Arrows   Select     ·     Wheel / PgUp / PgDn   Scroll", l.gridX(), footerY);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(MINT);
        gc.fillText("Tab / Esc   Close", l.x + l.w - UI.number("closeHintRightInset", 28), footerY);
        gc.restore();
    }

    private void drawGrid(GraphicsContext gc, Layout l, List<InventoryItem> items) {
        double corner = UI.number("tileCornerCut", 10);
        double iconPadding = UI.number("tileIconPadding", 9);
        double iconTop = UI.number("tileIconTop", 5);
        double iconHeight = UI.number("tileIconHeight", 47);
        double labelInset = UI.number("tileLabelBottomInset", 10);
        double labelPadding = UI.number("tileLabelPadding", 7.5);
        for (int slot = 0; slot < COLUMNS * ROWS; slot++) {
            int index = firstRow * COLUMNS + slot;
            double x = l.gridX() + slot % COLUMNS * (l.cellWidth + GAP);
            double y = l.gridY() + slot / COLUMNS * ROW_HEIGHT;
            double w = l.cellWidth, h = ROW_HEIGHT - GAP;
            boolean active = index == selected && index < items.size();
            gc.setFill(active ? Color.web("#4e264b") : Color.web("#241c2d"));
            gc.fillPolygon(new double[]{x, x + w, x + w, x + w - corner, x},
                    new double[]{y, y, y + h - corner, y + h, y + h}, 5);
            if (index >= items.size()) continue;
            InventoryItem item = items.get(index);
            if (active) {
                gc.setFill(PINK);
                gc.fillRect(x, y, 4, h);
                gc.fillRect(x, y, w, 2);
            }
            drawImage(gc, item, x + iconPadding, y + iconTop, w - 2 * iconPadding, iconHeight);
            gc.setFill(PAPER);
            gc.setFont(LABEL);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(name(item), x + w / 2, y + h - labelInset, w - 2 * labelPadding);
            gc.setTextAlign(TextAlignment.LEFT);
        }
        int totalRows = (items.size() + COLUMNS - 1) / COLUMNS;
        if (totalRows > ROWS) {
            double trackX = l.gridX() + l.gridWidth + UI.number("gridScrollbarOffset", 8);
            double trackWidth = UI.number("scrollbarWidth", 3);
            double h = ROWS * ROW_HEIGHT - GAP;
            gc.setFill(Color.web("#32263b"));
            gc.fillRect(trackX, l.gridY(), trackWidth, h);
            gc.setFill(PINK);
            gc.fillRect(trackX, l.gridY() + h * firstRow / totalRows, trackWidth, h * ROWS / totalRows);
        }
    }

    private void drawDetails(GraphicsContext gc, Layout l, InventoryItem item) {
        double x = l.detailX(), y = l.gridY(), w = l.detailWidth();
        gc.setFill(MINT);
        gc.setFont(LABEL);
        gc.fillText(item.type().name(), x, y + UI.number("detailTypeY", 16), w);
        gc.setFont(TITLE);
        gc.setFill(PAPER);
        gc.fillText(name(item), x, y + UI.number("detailTitleY", 50), w);
        double imageY = y + UI.number("detailImageY", 67);
        double imageHeight = UI.number("detailImageHeight", 114);
        double imagePaddingX = UI.number("detailImagePaddingX", 14);
        double imagePaddingY = UI.number("detailImagePaddingY", 8);
        gc.setFill(Color.web("#271e31"));
        gc.fillRect(x, imageY, w, imageHeight);
        drawImage(gc, item, x + imagePaddingX, imageY + imagePaddingY,
                w - 2 * imagePaddingX, imageHeight - 2 * imagePaddingY);
        gc.setFill(PINK);
        gc.fillRect(x, y + UI.number("descriptionRuleY", 196), UI.number("descriptionRuleWidth", 23), 2);
        gc.setFill(PAPER);
        gc.setFont(LABEL);
        gc.fillText("DESCRIPTION", x, y + UI.number("descriptionLabelY", 222));

        if (describedItem != item || descriptionWidth != w) {
            if (describedItem != item) descriptionScroll = 0;
            describedItem = item;
            descriptionWidth = w;
            Text text = new Text(description(item));
            text.setFont(BODY);
            text.setFill(MUTED);
            text.setWrappingWidth(w - UI.number("descriptionWrapInset", 10));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            descriptionImage = text.snapshot(params, null);
            descriptionScroll = Math.min(descriptionScroll, Math.max(0, descriptionImage.getHeight() - DESCRIPTION_HEIGHT));
        }
        double height = Math.min(DESCRIPTION_HEIGHT, descriptionImage.getHeight());
        double dy = y + UI.number("descriptionY", 235);
        gc.drawImage(descriptionImage, 0, descriptionScroll, descriptionImage.getWidth(), height,
                x, dy, descriptionImage.getWidth(), height);
        if (descriptionImage.getHeight() > DESCRIPTION_HEIGHT) {
            gc.setFill(MINT);
            double barWidth = UI.number("scrollbarWidth", 3);
            gc.fillRect(x + w - barWidth, dy + height * descriptionScroll / descriptionImage.getHeight(),
                    barWidth, height * height / descriptionImage.getHeight());
        }
    }

    private String name(InventoryItem item) {
        return item.name();
    }

    private String description(InventoryItem item) {
        if (!item.description().isBlank()) return item.description();
        return switch (item.type()) {
            case KEY -> "Use this key on the matching lock.";
            case EVIDENCE -> "Evidence collected while exploring.";
            case NOTE -> "A note collected while exploring.";
            case GIFT -> "A gift for Free Time.";
            case NORMAL -> "An item picked up while exploring.";
        };
    }

    private void drawImage(GraphicsContext gc, InventoryItem item, double x, double y, double w, double h) {
        String path = item.image();
        if (path == null || path.isBlank()) return;
        Image image = images.computeIfAbsent(path, ImageLoader::load);
        if (image.getWidth() <= 1 && image.getHeight() <= 1) return;
        double scale = Math.min(w / image.getWidth(), h / image.getHeight());
        double width = image.getWidth() * scale, height = image.getHeight() * scale;
        gc.drawImage(image, x + (w - width) / 2, y + (h - height) / 2, width, height);
    }
}
