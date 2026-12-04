package org.example.UI.View.Renderers.HUD.Records;

import javafx.geometry.Point2D;
import org.example.Trial.SlashRebuttal;
import java.util.List;

public record RebuttalPhrase(SlashRebuttal round, SlashRebuttal.Line line, double x, double y,
                      double tilt, double opacity, List<RebuttalSection> sections, double top, double bottom,
                      double targetLeft, double targetRight, boolean targetOpen) {
    public Point2D local(Point2D point) {
        double radians = Math.toRadians(tilt);
        double dx = point.getX() - x;
        double dy = point.getY() - y;
        return new Point2D(dx * Math.cos(radians) + dy * Math.sin(radians),
                -dx * Math.sin(radians) + dy * Math.cos(radians));
    }

    public Point2D sectionCenter(int section) {
        RebuttalSection part = sections.get(section);
        double distance = (part.left() + part.right()) * .5;
        double radians = Math.toRadians(tilt);
        return new Point2D(x + distance * Math.cos(radians), y + distance * Math.sin(radians) - 14);
    }
}
