package org.example.UI.View.Renderers.HUD;

import javafx.geometry.Point2D;
import org.example.UI.View.GameViewport;

/** Computes the visible blade and the collision segment from the same orbit. */
public final class RebuttalBlade {
    private static final HudLayout LAYOUT = HudLayout.section("rebuttal");
    private static final Point2D CENTER = new Point2D(
            LAYOUT.number("bladeCenterX", GameViewport.BASE_WIDTH / 2.0), LAYOUT.number("bladeCenterY", 288));
    private static final Point2D REST_ANGLE = new Point2D(1, -1).normalize();
    private static final double EDGE_MARGIN = LAYOUT.number("bladeEdgeInset", 18);

    public record Stroke(Point2D from, Point2D to, Point2D center, Point2D handle, double radius) {}

    public static Stroke stroke(GameViewport view, Point2D aim) {
        Point2D radial = aim.subtract(CENTER);
        Point2D direction = radial.magnitude() < 1 ? REST_ANGLE : radial.normalize();
        Point2D opposite = direction.multiply(-1);
        Point2D from = CENTER.add(opposite.multiply(distanceToEdge(view, opposite)));
        Point2D to = CENTER.add(direction.multiply(distanceToEdge(view, direction)));
        double radius = Math.min(LAYOUT.number("bladeMaxRadius", 205), (view.height() - 125) * .45);
        return new Stroke(from, to, CENTER, CENTER.add(direction.multiply(radius)), radius);
    }

    private static double distanceToEdge(GameViewport view, Point2D direction) {
        double dx = direction.getX(), dy = direction.getY();
        double x = Math.abs(dx) < .0001 ? Double.POSITIVE_INFINITY
                : ((dx > 0 ? view.right() - EDGE_MARGIN : view.left() + EDGE_MARGIN) - CENTER.getX()) / dx;
        double y = Math.abs(dy) < .0001 ? Double.POSITIVE_INFINITY
                : ((dy > 0 ? view.bottom() - EDGE_MARGIN : view.top() + EDGE_MARGIN) - CENTER.getY()) / dy;
        return Math.min(x, y);
    }
}
