package org.example.UI.View.Renderers.HUD;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import org.example.Trial.NonStopDebateStatement;

final class DebateMotion {
    enum Entrance {
        SNAP(96, 8, 3, 1, 0, 0, 0),
        SLIDE(164, -67, 9, -5, 27, -4, 1),
        LIFT(176, 18, 38, 4, 18, -7, -1),
        ARC(176, 66, -7, 6, -26, 6, 1.5),
        INTERRUPT(128, 94, -9, 7, -22, 4, 1),
        HESITATE(168, -14, 26, -4, 19, -3, -1);

        final long duration;
        private final double entryX, entryY, entryAngle, travelX, travelY, travelAngle;

        Entrance(int millis, double entryX, double entryY, double entryAngle,
                 double travelX, double travelY, double travelAngle) {
            this.duration = millis * 1_000_000L;
            this.entryX = entryX;
            this.entryY = entryY;
            this.entryAngle = entryAngle;
            this.travelX = travelX;
            this.travelY = travelY;
            this.travelAngle = travelAngle;
        }

        Sample at(double entry, double reading, double exit) {
            double remaining = 1 - entry;
            double approach = remaining * remaining * remaining;
            double settle = Math.sin(Math.PI * entry) * entry * entry;
            double glide = reading * reading * (3 - 2 * reading);
            double leave = exit * exit;
            double bend = this == ARC ? -22 * Math.sin(Math.PI * entry) : 0;
            double direction = travelX > 0 ? 1 : -1;
            return new Sample(
                    entryX * (approach - .22 * settle) + travelX * glide + direction * 44 * leave,
                    entryY * approach + bend + travelY * glide - 7 * leave,
                    entryAngle * (approach - .3 * settle) + travelAngle * glide + direction * 2 * leave,
                    (1 - remaining * remaining) * (1 - leave));
        }
    }

    record Sample(double x, double y, double angle, double opacity) {}

    record Pose(double pivotX, double pivotY, double angle) {
        void apply(GraphicsContext gc) {
            gc.translate(pivotX, pivotY);
            gc.rotate(angle);
            gc.translate(-pivotX, -pivotY);
        }

        Point2D toLocal(double x, double y) {
            return rotate(x, y, -angle);
        }

        Pose shifted(double x, double y, double tilt) {
            return new Pose(pivotX + x, pivotY + y, angle + tilt);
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

    private DebateMotion() {}

    static Entrance choose(NonStopDebateStatement statement, String text, int seed) {
        if (statement.interrupts()) return Entrance.INTERRUPT;
        if (statement.hesitates()) return Entrance.HESITATE;
        if (text.codePointCount(0, text.length()) <= 24) return Entrance.SNAP;
        if (text.stripTrailing().endsWith("?")) return Entrance.LIFT;
        return switch (Math.floorMod(seed, 3)) {
            case 0 -> Entrance.SLIDE;
            case 1 -> Entrance.ARC;
            default -> Entrance.LIFT;
        };
    }
}
