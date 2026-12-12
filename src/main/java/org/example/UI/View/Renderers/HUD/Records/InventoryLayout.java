package org.example.UI.View.Renderers.HUD.Records;

import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.HudLayout;

/** All boxes use the same logical coordinates as GameViewport.gameX/gameY. */
public record InventoryLayout(double x, double y, double w, double h, double gridWidth) {
    private static final HudLayout UI = HudLayout.section("inventory");
    public static final int COLUMNS = Math.max(1, (int) UI.number("gridColumns", 4));
    public static final int ROWS = Math.max(1, (int) UI.number("gridRows", 4));
    public static final int PAGE_SIZE = COLUMNS * ROWS;
    public static final double GAP = Math.max(0, UI.number("cellGap", 10));
    private static final double COLUMN_GAP = UI.number("columnGap", 55);
    private static final double GRID_TOP = UI.number("contentTop", 126);
    private static final double GRID_HEIGHT = UI.number("gridHeight", 354);
    private static final double STACKED_HEIGHT = 900;

    public static InventoryLayout fit(GameViewport view) {
        double w = Math.min(view.width() - UI.number("windowMarginX", 64), UI.number("panelMaxWidth", 1120));
        boolean stacked = view.height() >= STACKED_HEIGHT;
        double h = stacked ? Math.min(view.height(), 1200) : GameViewport.BASE_HEIGHT;
        double grid = stacked ? w : Math.min(UI.number("gridMaxWidth", 464), w * UI.number("gridRatio", .47));
        return new InventoryLayout((GameViewport.BASE_WIDTH - w) / 2, (GameViewport.BASE_HEIGHT - h) / 2, w, h, grid);
    }

    public boolean stacked() { return h >= STACKED_HEIGHT; }
    private double gridHeight() { return GRID_HEIGHT + Math.max(0, h - STACKED_HEIGHT); }
    public double detailX() { return x + (stacked() ? w * .44 : gridWidth + COLUMN_GAP); }
    public double detailWidth() { return x + w - detailX(); }
    public double artX() { return stacked() ? x + w * .2 : detailX() + detailWidth() / 2; }
    public double artY() { return stacked() ? y + h - 205 : y + 185; }
    public double detailY() { return stacked() ? artY() - 76 : y + 351; }
    public double pageY() { return y + GRID_TOP + gridHeight() + 33; }
    public double footerY() { return y + h - 25; }

    public Box slot(int slot) {
        double dx = (gridWidth + GAP) / COLUMNS;
        double dy = (gridHeight() + GAP) / ROWS;
        return new Box(x + slot % COLUMNS * dx, y + GRID_TOP + slot / COLUMNS * dy, dx - GAP, dy - GAP);
    }

    public Box pageButton(int direction) {
        return new Box(x + gridWidth / 2 + direction * 92 - 29, pageY() - 17, 58, 34);
    }

    public Box closeButton() {
        return new Box(x + w - 158, footerY() - 25, 170, 50);
    }
}
