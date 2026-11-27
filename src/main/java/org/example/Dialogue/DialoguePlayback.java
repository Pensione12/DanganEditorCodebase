package org.example.Dialogue;

import javafx.geometry.Rectangle2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class DialoguePlayback {
    private static final Pattern GRAPHEME = Pattern.compile("\\X");
    private static final long MILLIS = 1_000_000;
    private record Glyph(int start, int end, long at, double top) {}

    private DialogueLine line;
    private TextFlow flow;
    private WritableImage image;
    private final List<Glyph> glyphs = new ArrayList<>();
    private int first, limit, visible;
    private double width, top;
    private long started;
    private boolean forced;

    public void begin(DialogueLine line) {
        this.line = line;
        image = null;
        first = limit = visible = 0;
        forced = false;
    }

    public boolean advance(long now) {
        if (image == null || visible < limit) {
            forced = true;
            if (image != null) visible = limit;
            return false;
        }
        if (limit == glyphs.size()) return true;
        first = limit;
        startPage(now);
        return false;
    }

    public void delay(long duration) { started += duration; }

    public boolean autoReady(long now) {
        return image != null && visible == limit
                && now - started >= revealTime() + 950 * MILLIS;
    }

    public boolean draw(GraphicsContext gc, double x, double y, double width, long now) {
        if (image == null || this.width != width) layout(gc, width, now);
        while (visible < limit && (forced || glyphs.get(visible).at - glyphs.get(first).at <= now - started)) visible++;
        if (visible > first) {
            gc.save();
            gc.beginPath();
            for (var element : flow.rangeShape(glyphs.get(first).start, glyphs.get(visible - 1).end)) {
                if (element instanceof MoveTo m) gc.moveTo(x + m.getX(), y + m.getY() - top);
                else if (element instanceof LineTo l) gc.lineTo(x + l.getX(), y + l.getY() - top);
                else if (element instanceof ClosePath) gc.closePath();
            }
            gc.clip();
            gc.drawImage(image, x, y - top);
            gc.restore();
        }
        return visible == limit;
    }

    private void layout(GraphicsContext gc, double width, long now) {
        this.width = width;
        String value = line == null || line.getText() == null ? "" : line.getText();
        Text text = new Text(value);
        text.setFont(gc.getFont());
        text.setFill(gc.getFill());
        flow = new TextFlow(text);
        String emphasis = line == null ? null : line.getEffect();
        int index = emphasis == null || emphasis.isBlank() ? -1 : value.indexOf(emphasis);
        if (index >= 0) {
            Text before = new Text(value.substring(0, index));
            Text accent = new Text(emphasis);
            Text after = new Text(value.substring(index + emphasis.length()));
            for (Text part : List.of(before, accent, after)) {
                part.setFont(gc.getFont());
                part.setFill(gc.getFill());
            }
            accent.setFill(Color.GOLD);
            flow.getChildren().setAll(before, accent, after);
        }
        flow.resize(width, Math.ceil(flow.prefHeight(width)));
        flow.layout();
        glyphs.clear();
        var matcher = GRAPHEME.matcher(value);
        long at = 0;
        int start = 0;
        while (matcher.find()) {
            String grapheme = matcher.group();
            if (grapheme.isBlank()) continue;
            double row = ((MoveTo) flow.caretShape(matcher.start(), true)[0]).getY();
            glyphs.add(new Glyph(start, matcher.end(), at, row));
            start = matcher.end();
            at += (22 + switch (grapheme) {
                case "," -> 60;
                case ".", "?", "!" -> 140;
                case "…" -> 270;
                default -> 0;
            }) * MILLIS;
        }
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        params.setViewport(new Rectangle2D(0, 0, Math.ceil(width), Math.max(1, flow.getHeight())));
        image = flow.snapshot(params, null);
        startPage(now);
    }

    private void startPage(long now) {
        started = now;
        visible = limit = first;
        if (first == glyphs.size()) return;
        top = glyphs.get(first).top;
        while (limit < glyphs.size() && glyphs.get(limit).top - top < 57) limit++;
    }

    private long revealTime() {
        return limit == first ? 0 : glyphs.get(limit - 1).at - glyphs.get(first).at;
    }
}
