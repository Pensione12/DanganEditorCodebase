package org.example.UI.View.Renderers.HUD.Records;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public record DebatePose(double pivotX, double pivotY, double angle) {
    public void apply(GraphicsContext gc) {
        gc.translate(pivotX, pivotY);
        gc.rotate(angle);
        gc.translate(-pivotX, -pivotY);
    }

    public Point2D toLocal(double x, double y) {
        return rotate(x, y, -angle);
    }

    public DebatePose shifted(double x, double y, double tilt) {
        return new DebatePose(pivotX + x, pivotY + y, angle + tilt);
    }

    private Point2D rotate(double x, double y, double degrees) {
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double dx = x - pivotX;
        double dy = y - pivotY;
        return new Point2D(pivotX + dx * cos - dy * sin, pivotY + dx * sin + dy * cos);
    }
}
