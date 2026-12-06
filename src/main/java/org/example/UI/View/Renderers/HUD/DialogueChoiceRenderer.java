package org.example.UI.View.Renderers.HUD;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueManager;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.DialogueChoiceLayout;

public final class DialogueChoiceRenderer {
    private static final HudLayout UI = HudLayout.section("dialogueChoice");
    private static final Color PANEL = Color.web("#1a1927", .96);
    private static final Color SELECTED = Color.web("#234350");
    private static final Color ACCENT = Color.web("#85e5e0");

    private DialogueChoiceRenderer() {}

    public static void render(GraphicsContext gc, GameViewport view, DialogueManager dialogue) {
        var options = dialogue.pendingChoice().options();
        var layout = layout(view, options.size(), dialogue.selectedOption());
        gc.save();
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, UI.number("fontSize", 18)));
        for (int i = layout.first(); i < layout.first() + layout.count(); i++) {
            var row = layout.row(i);
            boolean selected = i == dialogue.selectedOption();
            gc.setFill(selected ? SELECTED : PANEL);
            gc.fillRect(row.x(), row.y(), row.w(), row.h());
            if (selected) {
                gc.setFill(ACCENT);
                gc.fillRect(row.x(), row.y(), 4, row.h());
            }
            gc.setFill(selected ? ACCENT : Color.WHITE);
            gc.fillText(options.get(i).text(), row.x() + 16, row.y() + row.h() / 2, row.w() - 32);
        }
        gc.restore();
    }

    public static int optionAt(GameViewport view, DialogueManager dialogue, double x, double y) {
        var choice = dialogue.pendingChoice();
        if (choice == null) return -1;

        var layout = layout(view, choice.options().size(), dialogue.selectedOption());
        for (int i = layout.first(); i < layout.first() + layout.count(); i++) {
            if (layout.row(i).contains(x, y)) return i;
        }
        return -1;
    }

    private static DialogueChoiceLayout layout(GameViewport view, int total, int selected) {
        double rowHeight = Math.max(24, UI.number("rowHeight", 44));
        double gap = Math.max(0, UI.number("gap", 7));
        double pitch = rowHeight + gap;
        double bottom = view.bottom() - UI.number("bottomInset", 175);
        int count = Math.min(total, Math.max(1, (int) ((bottom - view.top() - 28 + gap) / pitch)));
        int first = Math.clamp(selected - count / 2, 0, total - count);
        double width = Math.min(UI.number("width", 370), view.width() - 48);
        double x = view.right() - UI.number("rightInset", 55) - width;
        double y = bottom - count * pitch + gap;
        return new DialogueChoiceLayout(x, y, width, rowHeight, pitch, first, count);
    }
}
