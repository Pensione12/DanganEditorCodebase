package org.example.UI.View;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** One uniform scale for the game art and the inverse transform for pointing.
 * The original 800 by 600 composition stays centered; other aspect ratios expose extra space. */
public record GameViewport(double scale, double left, double top) {
    public static final int BASE_WIDTH = 800;
    public static final int BASE_HEIGHT = 600;

    public static GameViewport fit(double width, double height) {
        double scale = Math.min(width / BASE_WIDTH, height / BASE_HEIGHT);
        return new GameViewport(scale, (BASE_WIDTH - width / scale) / 2,
                (BASE_HEIGHT - height / scale) / 2);
    }

    public double width()  { return BASE_WIDTH - 2 * left; }
    public double height() { return BASE_HEIGHT - 2 * top; }
    public double right()  { return BASE_WIDTH - left; }
    public double bottom() { return BASE_HEIGHT - top; }
    public double gameX(double pixel) { return left + pixel / scale; }
    public double gameY(double pixel) { return top + pixel / scale; }

    public void apply(GraphicsContext gc) {
        gc.setTransform(scale, 0, 0, scale, -left * scale, -top * scale);
    }

    /** Keep the center crop and the source image's aspect ratio as the viewport changes. */
    public void cover(GraphicsContext gc, Image image) {
        double zoom = Math.max(width() / image.getWidth(), height() / image.getHeight());
        double sw = width() / zoom, sh = height() / zoom;
        gc.drawImage(image, (image.getWidth() - sw) / 2, (image.getHeight() - sh) / 2,
                sw, sh, left, top, width(), height());
    }

    /** Stretch only the middle strips of a HUD texture. Corner artwork and labels stay registered. */
    public void frame(GraphicsContext gc, Image art, double leftCap, double rightCap, double topCap, double bottomCap) {
        if (art == null) return;

        if (leftCap < 0 || rightCap < 0 || topCap < 0 || bottomCap < 0
                || leftCap + rightCap >= BASE_WIDTH || topCap + bottomCap >= BASE_HEIGHT) {
            gc.drawImage(art, left, top, width(), height());
            return;
        }

        double[] x = {0, leftCap, BASE_WIDTH - rightCap, BASE_WIDTH};
        double[] y = {0, topCap, BASE_HEIGHT - bottomCap, BASE_HEIGHT};
        double[] dx = {left, left + leftCap, right() - rightCap, right()};
        double[] dy = {top, top + topCap, bottom() - bottomCap, bottom()};
        double sx = art.getWidth() / BASE_WIDTH, sy = art.getHeight() / BASE_HEIGHT;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (x[col + 1] == x[col] || y[row + 1] == y[row]) continue;
                gc.drawImage(art, x[col] * sx, y[row] * sy, (x[col+1] - x[col]) * sx,
                        (y[row+1] - y[row]) * sy, dx[col], dy[row],
                        dx[col+1] - dx[col], dy[row+1] - dy[row]);
            }
        }
    }

    public void portrait(GraphicsContext gc, Image image, double widthRatio, double heightRatio,
                         double centerX, double bottomOffset) {
        double h = Math.min(height() * heightRatio, width() * widthRatio * image.getHeight() / image.getWidth());
        double w = h * image.getWidth() / image.getHeight();
        gc.drawImage(image, centerX - w / 2, bottom() - bottomOffset - h, w, h);
    }
}
