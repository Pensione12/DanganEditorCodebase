package org.example.UI.View.Renderers.HUD;

import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Text;

public final class CanvasText {
    private CanvasText() {}

    static Bounds bounds(GraphicsContext gc, String value) {
        Text measure = new Text(value);
        measure.setFont(gc.getFont());
        return measure.getLayoutBounds();
    }

    public static void wrap(GraphicsContext gc, String value, double x, double y, double width, double leading) {
        String line = "";
        for (String word : value.split("\\s+")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && bounds(gc, next).getWidth() > width) {
                gc.fillText(line, x, y, width);
                y += leading;
                line = word;
            } else {
                line = next;
            }
        }
        gc.fillText(line, x, y, width);
    }
}
