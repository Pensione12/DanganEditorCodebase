package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Measure on selection/resize, then draw only the visible lines on each pulse. */
record HandbookText(List<String> lines, Font font, double width, double leading) {
    static HandbookText wrap(String value, Font font, double width) {
        Text measure = new Text();
        measure.setFont(font);
        var lines = new ArrayList<String>();
        for (String paragraph : value.split("\\R", -1)) {
            String line = "";
            for (String word : paragraph.split("\\s+")) {
                String candidate = line.isEmpty() ? word : line + " " + word;
                measure.setText(candidate);
                if (!line.isEmpty() && measure.getLayoutBounds().getWidth() > width) {
                    lines.add(line);
                    line = word;
                } else line = candidate;
            }
            lines.add(line);
        }
        return new HandbookText(lines, font, width, Math.ceil(font.getSize() * 1.32));
    }

    double height() { return lines.size() * leading; }

    void draw(GraphicsContext g, Color color, double x, double y) {
        g.setFont(font);
        g.setFill(color);
        for (var line : lines) {
            if (y > HandbookRenderer.TOP + HandbookRenderer.HEIGHT) break;
            if (y + leading >= HandbookRenderer.TOP) g.fillText(line, x, y + font.getSize(), width);
            y += leading;
        }
    }

    static void clip(GraphicsContext g, double x, double y, double w, double h) {
        g.beginPath();
        g.rect(x, y, w, h);
        g.closePath();
        g.clip();
    }
}
