package org.example.Dialogue;

import javafx.geometry.Rectangle2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class DialoguePlayback {
    private static final Pattern GRAPHEME = Pattern.compile("\\X");
    private static final long MILLIS = 1_000_000;
    private static final long AUTO_PAUSE = 950 * MILLIS;
    private static final long PAGE_IN_PROGRESS = Long.MIN_VALUE;
    private record Glyph(int end, long at, double top, double bottom) {}

    private final boolean instant;
    private DialogueLine line;
    private TextFlow flow;
    private WritableImage image;
    private final List<Glyph> glyphs = new ArrayList<>();
    private int pageStart, revealedThrough, visible, limit;
    private double width, height, cropTop;
    private Font font;
    private Paint paint;
    private long started;
    private long completedAt = PAGE_IN_PROGRESS;
    private boolean revealNextDraw;

    public DialoguePlayback() {
        this(false);
    }

    public DialoguePlayback(boolean instant) {
        this.instant = instant;
    }

    public void begin(DialogueLine line) {
        this.line = line;
        pageStart = revealedThrough = 0;
        clearPage();
    }

    public boolean advance(long now) {
        if (flow == null) {
            revealNextDraw = true;
            return false;
        }
        if (visible < limit) {
            revealTo(limit, now);
            return false;
        }
        if (limit == glyphs.size()) return true;
        pageStart += glyphs.get(limit - 1).end;
        clearPage();
        return false;
    }

    public boolean autoReady(long now) {
        return completedAt != PAGE_IN_PROGRESS && now - completedAt >= AUTO_PAUSE;
    }

    String visibleText() {
        return line == null || line.getText() == null ? "" : line.getText().substring(0, revealedThrough);
    }

    public void resumeAfter(long pausedNanos) {
        if (flow != null) started += pausedNanos;
        if (completedAt != PAGE_IN_PROGRESS) completedAt += pausedNanos;
    }

    public boolean draw(GraphicsContext gc, double x, double y, double width, double height, long now) {
        if (width <= 0 || height <= 0) return false;
        if (flow == null || this.width != width || this.height != height
                || !gc.getFont().equals(font) || !gc.getFill().equals(paint)) {
            layout(gc, width, height, now);
        }
        int count = visible;
        while (count < limit && (instant || revealNextDraw || glyphs.get(count).at <= now - started)) count++;
        revealTo(count, now);
        revealNextDraw = false;
        if (visible > 0) drawVisible(gc, x, y, glyphs.get(visible - 1).end);
        return visible == limit;
    }

    private void clearPage() {
        flow = null;
        image = null;
        visible = limit = 0;
        completedAt = PAGE_IN_PROGRESS;
        revealNextDraw = false;
    }

    private void revealTo(int count, long now) {
        visible = count;
        if (count > 0) revealedThrough = Math.max(revealedThrough, pageStart + glyphs.get(count - 1).end);
        if (count == limit && completedAt == PAGE_IN_PROGRESS) completedAt = now;
    }

    private void layout(GraphicsContext gc, double width, double height, long now) {
        boolean newPage = flow == null;
        this.width = width;
        this.height = height;
        font = gc.getFont();
        paint = gc.getFill();
        if (newPage) started = now;

        String value = line == null || line.getText() == null ? "" : line.getText();
        String page = value.substring(pageStart);
        flow = new TextFlow();
        String emphasis = line == null ? null : line.getEffect();
        int match = emphasis == null || emphasis.isBlank() ? -1 : value.indexOf(emphasis);
        if (match >= 0 && match + emphasis.length() > pageStart) {
            int from = Math.max(0, match - pageStart);
            int to = match + emphasis.length() - pageStart;
            flow.getChildren().setAll(text(page.substring(0, from), paint),
                    text(page.substring(from, to), Color.GOLD), text(page.substring(to), paint));
        } else {
            flow.getChildren().setAll(text(page, paint));
        }
        flow.resize(width, Math.ceil(flow.prefHeight(width)));
        flow.layout();
        measureGlyphs(page);

        visible = limit = 0;
        if (glyphs.isEmpty()) return;
        cropTop = Math.floor(glyphs.getFirst().top);
        while (limit < glyphs.size()
                && (limit == 0 || glyphs.get(limit).bottom <= cropTop + height + .1)) limit++;
        while (visible < limit && pageStart + glyphs.get(visible).end <= revealedThrough) visible++;
        if (visible < limit && completedAt != PAGE_IN_PROGRESS) {
            // Widening a completed page can expose more words. Resume the typewriter from there.
            started = now - (visible == 0 ? 0 : glyphs.get(visible - 1).at);
            completedAt = PAGE_IN_PROGRESS;
        }

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        params.setViewport(new Rectangle2D(0, cropTop, width, height));
        image = flow.snapshot(params, null);
    }

    private Text text(String value, Paint fill) {
        Text node = new Text(value);
        node.setFont(font);
        node.setFill(fill);
        return node;
    }

    private void measureGlyphs(String page) {
        glyphs.clear();
        var matcher = GRAPHEME.matcher(page);
        long at = 0;
        while (matcher.find()) {
            String grapheme = matcher.group();
            if (grapheme.isBlank()) continue;
            var caret = flow.caretShape(matcher.start(), true);
            double top = ((MoveTo) caret[0]).getY();
            double bottom = ((LineTo) caret[1]).getY();
            glyphs.add(new Glyph(matcher.end(), at, Math.min(top, bottom), Math.max(top, bottom)));
            at += (22 + switch (grapheme) {
                case "," -> 60;
                case ".", "?", "!" -> 140;
                case "…" -> 270;
                default -> 0;
            }) * MILLIS;
        }
    }

    private void drawVisible(GraphicsContext gc, double x, double y, int end) {
        double left = 0, right = 0, top = 0, bottom = 0;
        for (var element : flow.rangeShape(0, end)) {
            if (element instanceof MoveTo start) {
                drawRange(gc, x, y, left, top, right, bottom);
                left = right = start.getX();
                top = bottom = start.getY() - cropTop;
            } else if (element instanceof LineTo side) {
                left = Math.min(left, side.getX());
                right = Math.max(right, side.getX());
                top = Math.min(top, side.getY() - cropTop);
                bottom = Math.max(bottom, side.getY() - cropTop);
            }
        }
        drawRange(gc, x, y, left, top, right, bottom);
    }

    private void drawRange(GraphicsContext gc, double x, double y, double left, double top, double right, double bottom) {
        left = Math.max(0, left);
        top = Math.max(0, top);
        double w = Math.min(width, right) - left;
        double h = Math.min(height, bottom) - top;
        if (w > 0 && h > 0) gc.drawImage(image, left, top, w, h, x + left, y + top, w, h);
    }
}
