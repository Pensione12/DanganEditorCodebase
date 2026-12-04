package org.example.UI.View.Renderers.HUD.Records;

import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.HudLayout;

public record InventoryLayout(double x, double y, double w, double h, double gridWidth, double cellWidth) {
    private static final HudLayout UI = HudLayout.section("inventory");
    public static final int COLUMNS = Math.max(1, (int) UI.number("gridColumns", 3));
    public static final double GAP = Math.max(0, UI.number("cellGap", 10));
    private static final double PANEL_PADDING = UI.number("panelPadding", 24);
    private static final double COLUMN_GAP = UI.number("columnGap", 35);

    public static InventoryLayout fit(GameViewport view) {
        double w = Math.min(view.width() - UI.number("windowMarginX", 54), UI.number("panelMaxWidth", 1120));
        double h = UI.number("panelHeight", 530);
        double grid = (w - 2 * PANEL_PADDING - COLUMN_GAP) * UI.number("gridRatio", .51);
        double cell = Math.max(1, (grid - (COLUMNS - 1) * GAP) / COLUMNS);
        double centerX = UI.number("panelCenterX", 400);
        double centerY = UI.number("panelCenterY", 300);
        return new InventoryLayout(centerX - w / 2, centerY - h / 2, w, h, grid, cell);
    }

    public double gridX() { return x + PANEL_PADDING; }
    public double gridY() { return y + UI.number("contentTop", 89); }
    public double detailX() { return gridX() + gridWidth + COLUMN_GAP; }
    public double detailWidth() { return x + w - PANEL_PADDING - detailX(); }
}
