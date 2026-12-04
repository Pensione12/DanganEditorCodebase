package org.example.UI.View.Renderers.HUD.Records;

import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.HudLayout;

public record CaseFileListLayout(boolean strip, int first, int count, double span, double pitch) {
    private static final HudLayout UI = HudLayout.section("caseFile");
    public static final double LIST_LEFT = UI.number("listLeft", 32);
    private static final double LIST_PITCH = Math.max(1, UI.number("listRowPitch", 72));

    public static CaseFileListLayout fit(GameViewport v, int selected, int total) {
        boolean strip = v.height() >= v.width();
        double span = strip ? v.width() - LIST_LEFT - UI.number("stripRightInset", 32)
                : Math.min(UI.number("listMaxWidth", 375), v.width() * UI.number("listWidthRatio", .32));
        int visible = strip ? Math.max(1, (int) UI.number("stripItems", 3))
                : Math.max(1, (int) ((v.height() - UI.number("listReservedHeight", 190)) / LIST_PITCH));
        int count = Math.min(total, visible);
        int first = Math.max(0, Math.min(total - count, selected - count / 2));
        return new CaseFileListLayout(strip, first, count, span, strip ? span / Math.max(1, count) : LIST_PITCH);
    }
    public Box slot(int i) {
        return strip ? new Box(LIST_LEFT + i * pitch, UI.number("stripTop", 108),
                pitch - UI.number("stripItemGap", 5), UI.number("stripItemHeight", 56))
                : new Box(LIST_LEFT, UI.number("listTop", 116) + i * pitch,
                span, UI.number("listRowHeight", 64));
    }
}
