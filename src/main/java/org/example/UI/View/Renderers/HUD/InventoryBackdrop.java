package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.InventoryLayout;

/** Screen print and rotating rings behind the inventory. No item or input state. */
final class InventoryBackdrop {
    static final Color INK = Color.web("#0d0e18");
    static final Color PAPER = Color.web("#fffdf2");
    static final Color PINK = Color.web("#ff197e");
    static final Color YELLOW = Color.web("#ffe82e");
    static final Color AQUA = Color.web("#32f3e5");
    private static final Color SLATE = Color.web("#202232");
    private static final Color GHOST = Color.rgb(0, 29, 63, .105);
    private static final Color GLOW = Color.rgb(243, 255, 246, .55);
    private static final Paint SKY = new LinearGradient(0, 0, .35, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#43f3d9")), new Stop(1, Color.web("#00a7cc")));
    private static final ImagePattern DOTS = dots();

    private InventoryBackdrop() {}

    // One small repeating texture avoids drawing thousands of individual dots every frame.
    private static ImagePattern dots() {
        var tile = new WritableImage(32, 32);
        var pen = tile.getPixelWriter();
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                double d = Math.min(Math.hypot(x - 7.5, y - 7.5), Math.hypot(x - 23.5, y - 23.5));
                pen.setColor(x, y, Color.rgb(4, 6, 25, .26 * Math.clamp(5 - d, 0, 1)));
            }
        }
        return new ImagePattern(tile, 0, 0, 9, 9, false);
    }

    static void draw(GraphicsContext g, GameViewport v, InventoryLayout l, double seconds) {
        double left = v.left(), top = v.top(), bottom = v.bottom();
        double split = l.detailX() - 23;
        double cx = l.artX(), cy = l.artY();
        g.setFill(SKY);
        g.fillRect(left, top, v.width(), v.height());
        g.save();
        g.translate(cx, cy);
        g.setFill(GHOST);
        double length = v.width() + v.height();
        for (int i = 0; i < 18; i++) {
            g.beginPath();
            g.moveTo(0, 0);
            g.lineTo(length, 0);
            g.lineTo(length, length * .13);
            g.fill();
            g.rotate(20);
        }
        g.restore();
        g.setFill(DOTS);
        g.fillRect(left, top, v.width(), v.height());
        g.save();
        g.translate(cx, cy);
        if (l.stacked()) g.scale(.88, .88);
        rings(g, seconds);
        g.restore();

        if (l.stacked()) {
            double edge = l.pageY() + 33;
            g.setFill(SLATE);
            g.fillRect(left, top, v.width(), edge - top);
            g.setFill(DOTS);
            g.fillRect(left, top, v.width(), edge - top);
            g.setFill(PAPER);
            g.fillRect(left, edge, v.width(), 4);
            return;
        }

        // A diagonal spine separate from the hit boxes keeps the grid axis-aligned.
        double a = split + 36, b = split - 18;
        panel(g, left, top, bottom, a + 8, b + 8, PAPER);
        panel(g, left, top, bottom, a + 4, b + 4, INK);
        panel(g, left, top, bottom, a - 4, b - 4, SLATE);
        panel(g, left, top, bottom, a - 4, b - 4, DOTS);
        panel(g, left, top, bottom, a - 55, b - 235, Color.rgb(9, 9, 21, .53));
    }

    private static void panel(GraphicsContext g, double x, double top, double bottom,
                              double edgeTop, double edgeBottom, Paint color) {
        g.setFill(color);
        g.fillPolygon(new double[]{x, edgeTop, edgeBottom, x}, new double[]{top, top, bottom, bottom}, 4);
    }

    private static void rings(GraphicsContext g, double t) {
        g.setFill(Color.rgb(101, 255, 234, .61));
        g.fillOval(-131, -131, 262, 262);
        g.setStroke(GLOW);
        g.setLineWidth(2);
        g.strokeOval(-150, -150, 300, 300);
        g.strokeOval(-123, -123, 246, 246);
        g.setLineWidth(7);
        g.setStroke(PAPER);
        for (int i = 0; i < 3; i++) {
            double start = t * 10 + i * 120;
            g.strokeArc(-136, -136, 272, 272, start, 84, ArcType.OPEN);
            g.strokeArc(-136, -136, 272, 272, start + 89, 4, ArcType.OPEN);
        }
        g.setLineWidth(4);
        g.setStroke(INK);
        for (int i = 0; i < 4; i++) {
            g.strokeArc(-150, -150, 300, 300, i * 90 - t * 13, 17, ArcType.OPEN);
        }
        star(g, -125, -71, 16, YELLOW);
        star(g, 117, 74, 20, YELLOW);
        star(g, 145, 45, 8, PAPER);
        star(g, -137, 43, 9, PAPER);
    }

    private static void star(GraphicsContext g, double x, double y, double r, Paint color) {
        double d = r * .24;
        g.setFill(color);
        g.setStroke(INK);
        g.setLineWidth(2);
        g.beginPath();
        g.moveTo(x, y - r * 1.25);
        g.lineTo(x + d, y - d);
        g.lineTo(x + r, y);
        g.lineTo(x + d, y + d);
        g.lineTo(x, y + r * 1.25);
        g.lineTo(x - d, y + d);
        g.lineTo(x - r, y);
        g.lineTo(x - d, y - d);
        g.closePath();
        g.fill();
        g.stroke();
    }
}
