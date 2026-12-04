package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.TruthBulletPiece;

/** Animates a truth bullet nose-first from the right edge to the captured reticle. */
public final class TruthBulletEffects {
    public static final int TRAVEL_MILLIS = 235;
    static final int CONTACT_MILLIS = 55;
    private static final int BURST_MILLIS = 480;
    private static final HudLayout UI = HudLayout.section("trialEffects");
    private static final Image BULLET = UI.image("bulletImage", "/GameAssets/HUD/bullet.png");
    private static final Color GOLD = Color.web("#ffbd39");
    private static final Color HOT = Color.web("#fff5bb");
    private static final Color AMBER = Color.web("#ee7c24");
    private static final Color PINK = Color.web("#ff749d");
    private static final Color INK = Color.web("#702816");

    // Each outline clips a different piece of the same 64-unit, nose-left sprite.
    // Adjacent pieces share their jagged edges so they fit together at contact.
    private static final TruthBulletPiece[] PIECES = {
            new TruthBulletPiece(11, 0, -133, -27, -115, new double[]{-5,-25, 26,-25, 18,-2, 23,3, 13,25, -5,25}),
            new TruthBulletPiece(29,-5, -84,-106, 151, new double[]{26,-25, 47,-25, 34,-5, 38,0, 23,3, 18,-2}),
            new TruthBulletPiece(29, 6, -65, 72,-138, new double[]{23,3, 38,0, 32,8, 44,25, 13,25}),
            new TruthBulletPiece(46,-5, 42,-83,-174, new double[]{47,-25, 61,-25, 50,-3, 56,4, 38,0, 34,-5}),
            new TruthBulletPiece(47, 7, 23, 93, 130, new double[]{38,0, 56,4, 48,25, 44,25, 32,8}),
            new TruthBulletPiece(58, 0, 99, 17, 210, new double[]{61,-25, 75,-25, 75,25, 48,25, 56,4, 50,-3})
    };

    private TruthBulletEffects() {}

    private static double slope(GameViewport view, double x, double y) {
        double entryY = Math.clamp(y + 58, view.top() + 24, view.bottom() - 24);
        return Math.clamp((entryY - y) / Math.max(8, view.right() + 8 - x), -.22, .22);
    }

    static void flight(GraphicsContext gc, GameViewport view, double targetX, double targetY, double t) {
        double distance = Math.max(8, view.right() + 8 - targetX) * (1 - t * (.65 + .35 * t));
        double slope = slope(view, targetX, targetY);
        gc.save();
        gc.translate(targetX + distance, targetY + slope * distance);
        gc.rotate(Math.toDegrees(Math.atan(slope)));
        double size = 1 + 1.05 * (1 - t);
        gc.scale(size, size);
        drawWake(gc, t);
        drawShell(gc);
        gc.restore();
    }

    private static void drawWake(GraphicsContext gc, double t) {
        // Long tapered streaks stay behind the casing. The spiral rolls around the wake.
        gc.setFill(AMBER);
        gc.fillPolygon(new double[]{42, 77, 225, 96}, new double[]{1, -6, -2, 5}, 4);
        gc.setFill(HOT);
        gc.fillPolygon(new double[]{49, 78, 190}, new double[]{0, -3, -1}, 3);
        gc.setStroke(GOLD);
        gc.setLineWidth(1.8);
        gc.strokeLine(73, -9, 145, -9);
        gc.strokeLine(95, 9, 185, 9);
        gc.beginPath();
        for (int i = 0; i <= 36; i++) {
            double u = i / 36.0;
            double x = 49 + 121 * u;
            double y = (1 - u) * 13 * Math.sin(12 * u - 9 * t);
            if (i == 0) gc.moveTo(x, y);
            else gc.lineTo(x, y);
        }
        gc.setStroke(HOT);
        gc.stroke();
    }

    private static void drawShell(GraphicsContext gc) {
        if (BULLET == null) return;

        double width = UI.number("bulletWidth", 54);
        gc.save();
        gc.rotate(UI.number("bulletAngle", 41.5));
        gc.drawImage(BULLET, UI.number("bulletX", -.5), UI.number("bulletY", -46),
                width, width * BULLET.getHeight() / BULLET.getWidth());
        gc.restore();
    }

    static void impact(GraphicsContext gc, GameViewport view, double x, double y, double ms,
                       boolean accepted, boolean onText) {
        if (ms < 0 || ms >= CONTACT_MILLIS + BURST_MILLIS) return;
        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(Math.atan(slope(view, x, y))));
        if (accepted) {
            if (ms < CONTACT_MILLIS) {
                drawShell(gc);
                gc.setStroke(HOT);
                gc.setLineWidth(1.8);
                gc.strokePolyline(new double[]{22, 18, 23, 19}, new double[]{-9, -2, 3, 11}, 4);
                gc.strokePolyline(new double[]{39, 34, 38, 32, 35}, new double[]{-12, -5, 0, 8, 13}, 5);
            } else {
                double t = (ms - CONTACT_MILLIS) / BURST_MILLIS;
                drawSplinters(gc, t);
                drawPieces(gc, t);
            }
            drawContactFlash(gc, ms, GOLD);
        } else if (onText) {
            double t = Math.min(1, ms / 210);
            gc.setGlobalAlpha(1 - t);
            gc.save();
            gc.translate(34 * t, -58 * t + 16 * t * t);
            gc.rotate(96 * t);
            drawShell(gc);
            gc.restore();
            drawContactFlash(gc, ms, PINK);
        } else if (ms < 120) {
            // An empty shot flies through the reticle on the same heading.
            double t = ms / 120;
            gc.translate(-220 * t, 0);
            gc.setGlobalAlpha(1 - t);
            drawWake(gc, 1 + t);
            drawShell(gc);
        }
        gc.restore();
    }

    private static void drawPieces(GraphicsContext gc, double t) {
        double travel = t * (2 - t);
        gc.save();
        gc.setGlobalAlpha(1 - t * t);
        for (TruthBulletPiece piece : PIECES) {
            gc.save();
            gc.translate(piece.pivotX() + piece.dx() * travel, piece.pivotY() + piece.dy() * travel + 48 * t * t);
            gc.rotate(piece.spin() * t);
            gc.translate(-piece.pivotX(), -piece.pivotY());
            double[] edge = piece.outline();
            gc.beginPath();
            gc.moveTo(edge[0], edge[1]);
            for (int i = 2; i < edge.length; i += 2) gc.lineTo(edge[i], edge[i + 1]);
            gc.closePath();
            gc.clip();
            drawShell(gc);
            gc.restore();
        }
        gc.restore();
    }

    private static void drawContactFlash(GraphicsContext gc, double ms, Color color) {
        if (ms >= 140) return;
        double fade = 1 - ms / 140;
        gc.save();
        gc.setGlobalAlpha(gc.getGlobalAlpha() * fade * fade);
        gc.setStroke(color);
        gc.setLineWidth(1.5 + 2 * fade);
        double radius = 8 + 44 * (1 - fade * fade);
        gc.strokeOval(-radius * .46, -radius, radius * .92, radius * 2);
        double[] starX = {-65, -7, 2, 5, 27, 5, -2, -8};
        double[] starY = {0, -5, -32, -6, 0, 6, 29, 5};
        gc.setStroke(INK);
        gc.setLineWidth(3);
        gc.strokePolygon(starX, starY, 8);
        gc.setFill(HOT);
        gc.fillPolygon(starX, starY, 8);
        gc.restore();
    }

    private static void drawSplinters(GraphicsContext gc, double t) {
        double travel = t * (2 - t);
        gc.save();
        if (t < .56) {
            double wave = t / .56;
            double radius = 12 + 81 * wave * (2 - wave);
            gc.setGlobalAlpha((1 - wave) * .88);
            gc.save();
            gc.translate(-16 * wave, 0);
            gc.scale(.66, 1);
            gc.setStroke(INK);
            gc.setLineWidth(6 * (1 - wave) + 1);
            gc.strokeArc(-radius, -radius, radius * 2, radius * 2, 53, 241, ArcType.OPEN);
            gc.setStroke(HOT);
            gc.setLineWidth(3 * (1 - wave) + 1);
            gc.strokeArc(-radius, -radius, radius * 2, radius * 2, 53, 241, ArcType.OPEN);
            gc.restore();
        }
        gc.setGlobalAlpha(1 - travel * t);
        for (int i = 0; i < 15; i++) {
            // Most streaks follow the shot through the words, some kick back past the casing.
            double angle = i < 10 ? 115 + i * 14 : (i - 12) * 32;
            double reach = 66 + (37 * i % 102);
            gc.save();
            gc.rotate(angle);
            double tip = 8 + reach * travel;
            double length = Math.min(tip, (17 + (17 * i % 34)) * (1 - t));
            double[] shardX = {tip, tip - length * .7, tip - length};
            double[] shardY = {0, -2.1 - i % 3, 1};
            gc.setStroke(INK);
            gc.setLineWidth(1.35);
            gc.strokePolygon(shardX, shardY, 3);
            gc.setFill(i % 3 == 0 ? HOT : GOLD);
            gc.fillPolygon(shardX, shardY, 3);
            gc.restore();
        }
        gc.restore();
    }
}
