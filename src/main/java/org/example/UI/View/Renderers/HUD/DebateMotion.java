package org.example.UI.View.Renderers.HUD;

import org.example.Trial.NonStopDebateStatement;
import org.example.UI.View.Renderers.HUD.Records.DebateMotionSample;

final class DebateMotion {
    enum Entrance {
        SNAP(8, 3, 1, 0, 0, 0),
        SLIDE(-67, 9, -5, 27, -4, 1),
        LIFT(18, 38, 4, 18, -7, -1),
        ARC(66, -7, 6, -26, 6, 1.5),
        INTERRUPT(94, -9, 7, -22, 4, 1),
        HESITATE(-14, 26, -4, 19, -3, -1);

        private final double entryX, entryY, entryAngle, travelX, travelY, travelAngle;

        Entrance(double entryX, double entryY, double entryAngle,
                 double travelX, double travelY, double travelAngle) {
            this.entryX = entryX;
            this.entryY = entryY;
            this.entryAngle = entryAngle;
            this.travelX = travelX;
            this.travelY = travelY;
            this.travelAngle = travelAngle;
        }

        DebateMotionSample at(double entry, double reading, double exit) {
            double remaining = 1 - entry;
            double approach = remaining * remaining * remaining;
            double settle = Math.sin(Math.PI * entry) * entry * entry;
            double glide = reading * reading * (3 - 2 * reading);
            double leave = exit * exit;
            double bend = this == ARC ? -22 * Math.sin(Math.PI * entry) : 0;
            double direction = travelX > 0 ? 1 : -1;
            return new DebateMotionSample(
                    entryX * (approach - .22 * settle) + travelX * glide + direction * 44 * leave,
                    entryY * approach + bend + travelY * glide - 7 * leave,
                    entryAngle * (approach - .3 * settle) + travelAngle * glide + direction * 2 * leave,
                    (1 - remaining * remaining) * (1 - leave));
        }
    }

    private DebateMotion() {}

    static Entrance choose(NonStopDebateStatement statement) {
        return Entrance.valueOf(statement.entranceStyle().name());
    }
}
