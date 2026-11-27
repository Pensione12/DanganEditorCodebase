package org.example.UI.View.Renderers.HUD;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Map.Characters.GameMapCharacter;
import org.example.States.SpriteStates;
import org.example.Trial.SlashRebuttal;
import org.example.UI.View.GameViewport;
import org.example.World.GameWorld;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;

public final class SlashRebuttalRenderer {
    public record Hit(int section, boolean target) {}

    private static final Color INK = Color.web("#0a1325");
    private static final Color PAPER = Color.web("#edf6ff");
    private static final Color CYAN = Color.web("#80f2ff");
    private static final Color GOLD = Color.web("#ffd56b");
    private static final Color ERROR = Color.web("#ff857b");
    private static final Color VIOLET = Color.web("#ba94ef");
    private static final Font TITLE = Font.font("Arial", FontWeight.EXTRA_BOLD, 33);
    private static final Font PHRASE = Font.font("Arial", FontWeight.EXTRA_BOLD, 35);
    private static final Font REPLY = Font.font("Arial", FontWeight.BOLD, 24);
    private static final Font SMALL = Font.font("Arial", FontWeight.BOLD, 14);
    private static final Font LABEL = Font.font("Arial", FontWeight.BOLD, 17);
    private static final long MILLIS = 1_000_000L;
    private static final long SWING_LOCK = 185 * MILLIS;
    private static final long CUT_HOLD = 300 * MILLIS;
    private static final long FINISH_HOLD = 840 * MILLIS;
    private static final Pattern WORD = Pattern.compile("(?U)\\S+");

    private static Phrase frame;
    private static Strike effect;
    private static final Deque<Strike> fragments = new ArrayDeque<>();
    private static Hit pendingHit = new Hit(-1, false);
    private static SlashRebuttal board;
    private static double barrierX = GameViewport.BASE_WIDTH * .5;
    private static long barrierFrame;

    private record Strike(SlashRebuttal round, Phrase phrase, int section, Point2D start, Point2D end,
                          SlashRebuttal.Strike result, long time) {}

    private record Section(String text, double left, double right, boolean cut) {}

    private record Phrase(SlashRebuttal round, SlashRebuttal.Line line, double x, double y,
                          double tilt, double opacity, List<Section> sections, double top, double bottom,
                          double targetLeft, double targetRight, boolean targetOpen) {
        Point2D local(Point2D point) {
            double radians = Math.toRadians(tilt);
            double dx = point.getX() - x;
            double dy = point.getY() - y;
            return new Point2D(dx * Math.cos(radians) + dy * Math.sin(radians),
                    -dx * Math.sin(radians) + dy * Math.cos(radians));
        }

        Point2D sectionCenter(int section) {
            Section part = sections.get(section);
            double distance = (part.left() + part.right()) * .5;
            double radians = Math.toRadians(tilt);
            return new Point2D(x + distance * Math.cos(radians), y + distance * Math.sin(radians) - 14);
        }
    }

    private SlashRebuttalRenderer() {}

    public static void render(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        SlashRebuttal round = world.getTrialManager().getActiveRebuttal();
        if (round == null) {
            hide();
            return;
        }
        if (effect != null && effect.round() != round) {
            effect = null;
            hide();
        }
        updateBarrier(round, view, now);
        long age = effect == null ? Long.MAX_VALUE : now - effect.time();
        boolean finishing = round.isFinished();
        boolean hold = effect != null && effect.result() == SlashRebuttal.Strike.CUT && age < CUT_HOLD;
        String interlude = hold ? null : round.getInterlude();
        SlashRebuttal.Line speaker = (hold || interlude != null) && effect != null && effect.phrase() != null
                ? effect.phrase().line() : round.getCurrentLine();

        gc.save();
        gc.setTextAlign(TextAlignment.LEFT);
        drawArena(gc, world, view, speaker, interlude != null);
        drawHeader(gc, world, view, round, speaker);
        drawTray(gc, world, view, interlude != null);

        double recoil = effect != null && effect.result() == SlashRebuttal.Strike.DEFLECTED ? dampedShake(age) : 0;
        frame = hold || finishing || interlude != null ? null : measure(gc, view, round, recoil);
        if (frame != null) drawPhrase(gc, frame);
        fragments.removeIf(strike -> strike.round() != round || now - strike.time() >= 320 * MILLIS);
        for (Strike strike : fragments) {
            drawSplit(gc, strike, clamp((now - strike.time()) / (320.0 * MILLIS)));
        }

        if (effect != null && age < 520 * MILLIS) {
            drawStrike(gc, view, effect, age);
        }
        if (finishing) drawVerdict(gc, view, age);
        if (interlude != null) {
            drawReply(gc, world, view, interlude);
        }
        gc.restore();
    }

    public static Hit hit(SlashRebuttal round, Point2D start, Point2D end) {
        pendingHit = findHit(round, start, end);
        return pendingHit;
    }

    private static Hit findHit(SlashRebuttal round, Point2D start, Point2D end) {
        if (frame == null || frame.round() != round || round.getInterlude() != null
                || frame.line() != round.getCurrentLine()
                || frame.opacity() < .4) return new Hit(-1, false);
        Point2D from = frame.local(start);
        Point2D to = frame.local(end);
        if (frame.targetOpen() && intersects(from, to, frame.targetLeft() - 4, frame.targetRight() + 4,
                frame.top() - 5, frame.bottom() + 5)) {
            return new Hit(0, true);
        }
        int nearest = -1;
        double distance = Double.POSITIVE_INFINITY;
        Point2D center = from.midpoint(to);
        for (int index = 0; index < frame.sections().size(); index++) {
            Section part = frame.sections().get(index);
            if (part.cut() || !intersects(from, to, part.left() - 4, part.right() + 4,
                    frame.top() - 5, frame.bottom() + 5)) continue;
            double away = Math.abs(center.getX() - (part.left() + part.right()) * .5);
            if (away < distance) {
                distance = away;
                nearest = index;
            }
        }
        return new Hit(nearest, false);
    }

    public static void showStrike(SlashRebuttal round, Point2D start, Point2D end,
                                  SlashRebuttal.Strike result, long now) {
        Phrase struck = frame != null && frame.round() == round && pendingHit.section() >= 0 ? frame : null;
        effect = new Strike(round, struck, struck == null ? -1 : pendingHit.section(), start, end, result, now);
        if (struck != null && (result == SlashRebuttal.Strike.PARTIAL || result == SlashRebuttal.Strike.CUT
                || result == SlashRebuttal.Strike.SUCCESS)) {
            fragments.addLast(effect);
        }
        pendingHit = new Hit(-1, false);
    }

    public static boolean isStrikeAnimating(SlashRebuttal round, long now) {
        if (effect == null || effect.round() != round) return false;
        long duration = effect.result() == SlashRebuttal.Strike.CUT ? CUT_HOLD : SWING_LOCK;
        return now - effect.time() < duration;
    }

    public static boolean isSuccessAnimationFinished(SlashRebuttal round, long now) {
        return effect != null && effect.round() == round && effect.result() == SlashRebuttal.Strike.SUCCESS
                && now - effect.time() >= FINISH_HOLD;
    }

    public static void hide() {
        frame = null;
        pendingHit = new Hit(-1, false);
    }

    private static Phrase measure(GraphicsContext gc, GameViewport view, SlashRebuttal round, double recoil) {
        SlashRebuttal.Line line = round.getCurrentLine();
        if (line == null) return null;
        gc.setFont(PHRASE);
        Bounds bounds = CanvasText.bounds(gc, line.text());
        double width = Math.min(bounds.getWidth(), 610);
        double textScale = width / Math.max(1, bounds.getWidth());
        double p = round.getLineProgress();
        int lane = round.getLineIndex() % 3;
        double direction = round.getLineIndex() % 2 == 0 ? 1 : -1;
        double x = view.left() + view.width() * .5 + direction * (2 * p - 1) * 94 + recoil;
        double y = 306 + (lane - 1) * 52 + direction * (p - .5) * 47;
        double tilt = direction * (7 - p * 11);
        double opacity = ease(Math.min(p / .13, (1 - p) / .11));
        double left = 0;
        double right = 0;
        if (line.isWeakPoint()) {
            left = textScale * CanvasText.bounds(gc, line.text().substring(0, line.targetStart())).getWidth()
                    - width / 2;
            right = textScale * CanvasText.bounds(gc, line.text().substring(0, line.targetEnd())).getWidth()
                    - width / 2;
        }
        List<Section> sections = measureSections(gc, round, line.text(), width, textScale);
        return new Phrase(round, line, x, y, tilt, opacity, sections, bounds.getMinY(), bounds.getMaxY(),
                left, right, round.isTargetOpen());
    }

    private static List<Section> measureSections(GraphicsContext gc, SlashRebuttal round, String text,
                                                 double width, double textScale) {
        int count = round.getRequiredCuts();
        if (count == 1) return List.of(new Section(text, -width / 2, width / 2, round.isSectionCut(0)));

        List<Integer> starts = new ArrayList<>();
        List<Integer> ends = new ArrayList<>();
        var words = WORD.matcher(text);
        while (words.find()) {
            starts.add(words.start());
            ends.add(words.end());
        }
        List<Section> sections = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            int start = starts.get(index * starts.size() / count);
            int end = ends.get((index + 1) * ends.size() / count - 1);
            double left = CanvasText.bounds(gc, text.substring(0, start)).getWidth() * textScale - width / 2;
            String part = text.substring(start, end);
            double right = left + CanvasText.bounds(gc, part).getWidth() * textScale;
            sections.add(new Section(part, left, right, round.isSectionCut(index)));
        }
        return sections;
    }

    private static void updateBarrier(SlashRebuttal round, GameViewport view, long now) {
        double center = view.left() + view.width() / 2;
        if (board != round) {
            board = round;
            barrierX = center;
            barrierFrame = now;
        }
        double target = center - round.getAdvantage() * Math.min(166, view.width() * .18);
        double elapsed = Math.max(0, Math.min(200 * MILLIS, now - barrierFrame));
        barrierX += (target - barrierX) * (1 - Math.exp(-elapsed / (125.0 * MILLIS)));
        barrierFrame = now;
    }

    private static void drawArena(GraphicsContext gc, GameWorld world, GameViewport view, SlashRebuttal.Line line,
                                  boolean replying) {
        double left = view.left(), top = view.top();
        double width = view.width(), height = view.height();
        double bottom = view.bottom() - 93;
        double centerY = top + (bottom - top) * .49;
        double[] seamX = {barrierX - 24, barrierX + 9, barrierX - 9, barrierX + 24};
        double[] seamY = {top, centerY - 17, centerY + 17, bottom};
        GameMapCharacter opponent = line == null || line.speaker() == null ? null : world.getCharacterByName(line.speaker());
        drawArenaSide(gc, view, seamX, seamY, true, world.getPlayer(), replying ? SpriteStates.EXCITED : SpriteStates.HAPPY,
                replying ? .96 : .72);
        drawArenaSide(gc, view, seamX, seamY, false, opponent, line == null ? null : line.emotion(), replying ? .48 : .85);

        gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, INK.deriveColor(0, 1, 1, .82)), new Stop(.34, Color.TRANSPARENT),
                new Stop(.79, Color.TRANSPARENT), new Stop(1, INK.deriveColor(0, 1, 1, .8))));
        gc.fillRect(left, top, width, height);
        gc.setStroke(CYAN.deriveColor(0, 1, 1, .15));
        gc.setLineWidth(14);
        gc.strokePolyline(seamX, seamY, seamX.length);
        gc.setStroke(INK);
        gc.setLineWidth(5);
        gc.strokePolyline(seamX, seamY, seamX.length);
        gc.setStroke(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, CYAN), new Stop(1, VIOLET)));
        gc.setLineWidth(2);
        gc.strokePolyline(seamX, seamY, seamX.length);
    }

    private static void drawArenaSide(GraphicsContext gc, GameViewport view, double[] seamX, double[] seamY,
                                      boolean playerSide, GameMapCharacter fighter, SpriteStates pose, double opacity) {
        double edge = playerSide ? view.left() : view.right();
        double top = view.top(), height = view.height();
        double bottom = seamY[seamY.length - 1];
        double[] polygonX = {edge, seamX[0], seamX[1], seamX[2], seamX[3], edge};
        double[] polygonY = {top, seamY[0], seamY[1], seamY[2], bottom, bottom};
        Color tint = playerSide ? CYAN : VIOLET;
        Color sideInk = playerSide ? Color.web("#132d3c", .89) : Color.web("#36253e", .89);
        gc.setFill(new LinearGradient(playerSide ? 0 : 1, 0, playerSide ? 1 : 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, sideInk), new Stop(1, INK.deriveColor(0, 1, 1, .76))));
        gc.fillPolygon(polygonX, polygonY, polygonX.length);

        double left = playerSide ? edge : barrierX + 24;
        double right = playerSide ? barrierX - 24 : edge;
        gc.setStroke(tint.deriveColor(0, 1, 1, .12));
        gc.setLineWidth(1);
        for (double x = left + 18; x + 82 < right; x += 43) {
            gc.strokeLine(playerSide ? x : x + 82, top, playerSide ? x + 82 : x, bottom);
        }

        Image image = fighter == null ? null : fighter.getSprite(pose == null ? SpriteStates.HAPPY : pose);
        if (image != null && image.getHeight() > 0) {
            double h = Math.min(485, Math.min(height * .77, (right - left - 22) * image.getHeight() / image.getWidth()));
            double w = h * image.getWidth() / image.getHeight();
            double center = (left + right) / 2;
            gc.save();
            gc.setGlobalAlpha(opacity);
            gc.drawImage(image, center - w * .5, view.bottom() - h - 58, w, h);
            gc.restore();
        }
    }

    private static void drawHeader(GraphicsContext gc, GameWorld world, GameViewport view, SlashRebuttal round,
                                   SlashRebuttal.Line line) {
        double left = view.left() + 36;
        double y = view.top() + 105;
        gc.setFill(CYAN);
        gc.fillRect(left, y - 23, 5, 52);
        gc.setFont(TITLE);
        gc.setFill(PAPER);
        gc.fillText("Rebuttal Duel", left + 15, y + 3);
        gc.setFont(LABEL);
        gc.setFill(CYAN);
        gc.fillText(world.getPlayer().getName(), left + 16, y + 27);

        int count = round.getLineCount();
        int visible = Math.min(count, 12);
        int first = Math.max(0, Math.min(count - visible, round.getLineIndex() - visible + 1));
        double right = view.right() - 39;
        for (int slot = 0; slot < visible; slot++) {
            int index = first + slot;
            gc.setFill(index < round.getLineIndex() || round.getInterlude() != null || round.isFinished() ? CYAN
                    : index == round.getLineIndex() ? GOLD : Color.web("#678395", .53));
            gc.fillRect(right - (visible - slot) * 17, y - 9, 12, 5);
        }
        gc.setFont(SMALL);
        gc.setFill(PAPER);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("Round " + (round.getRoundIndex() + 1) + " / " + round.getRoundCount(), right, y + 15);
        if (line != null && line.speaker() != null) {
            gc.setFont(LABEL);
            gc.setFill(VIOLET);
            gc.fillText(line.speaker(), right, y + 37);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawTray(GraphicsContext gc, GameWorld world, GameViewport view, boolean replying) {
        double left = view.left(), bottom = view.bottom();
        gc.setFill(INK);
        gc.fillRect(left, bottom - 94, view.width(), 94);
        gc.setStroke(Color.web("#6bbfd2", .56));
        gc.setLineWidth(1);
        gc.strokeLine(left, bottom - 94, view.right(), bottom - 94);
        if (replying) return;
        gc.setFont(SMALL);
        gc.setFill(GOLD);
        gc.fillText("EVIDENCE EDGE", left + 36, bottom - 69);
        gc.setFont(LABEL);
        gc.setFill(PAPER);
        var evidence = world.getTrialManager().getSelectedTruthBullet();
        gc.fillText(evidence == null ? "No evidence equipped" : evidence.getTitle(),
                left + 36, bottom - 43, view.width() * .48 - 40);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(SMALL);
        gc.fillText("Click / Space   Slash", view.right() - 35, bottom - 67);
        gc.fillText("Right click / Shift + Space   Evidence cut", view.right() - 35, bottom - 43);
        gc.setFill(Color.web("#b1c6d5"));
        gc.fillText("Tab   Switch evidence    ·    E   Case File", view.right() - 35, bottom - 19);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawReply(GraphicsContext gc, GameWorld world, GameViewport view, String line) {
        double w = Math.min(710, view.width() - 78), x = (GameViewport.BASE_WIDTH - w) / 2;
        double y = view.bottom() - 225;
        gc.setFill(INK.deriveColor(0, 1, 1, .96));
        gc.fillRoundRect(x, y, w, 151, 12, 12);
        gc.setStroke(CYAN);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, w, 151, 12, 12);
        gc.setFill(CYAN);
        gc.fillRect(x + 19, y + 18, 4, 18);
        gc.setFont(LABEL);
        gc.fillText(world.getPlayer().getName(), x + 32, y + 32);
        gc.setFont(REPLY);
        gc.setFill(PAPER);
        CanvasText.wrap(gc, line, x + 24, y + 69, w - 48, 26);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(SMALL);
        gc.setFill(CYAN);
        gc.fillText("Enter / Click   Continue", x + w - 24, y + 130);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawPhrase(GraphicsContext gc, Phrase phrase) {
        for (int i = 0; i < phrase.sections().size(); i++) {
            if (!phrase.sections().get(i).cut()) drawSection(gc, phrase, i, 0, 0, 0, phrase.opacity(), true);
        }
    }

    private static void drawSection(GraphicsContext gc, Phrase phrase, int index, double dx, double dy, double tilt,
                                    double alpha, boolean drawGuide) {
        gc.save();
        gc.translate(phrase.x() + dx, phrase.y() + dy);
        gc.rotate(phrase.tilt() + tilt);
        gc.setGlobalAlpha(clamp(alpha));
        gc.setFont(PHRASE);
        gc.setStroke(INK);
        gc.setLineWidth(8);
        gc.setFill(PAPER);
        Section part = phrase.sections().get(index);
        double width = part.right() - part.left();
        gc.strokeText(part.text(), part.left(), 0, width);
        gc.fillText(part.text(), part.left(), 0, width);
        if (phrase.line().isWeakPoint()) {
            gc.beginPath();
            gc.rect(phrase.targetLeft(), phrase.top() - 10,
                    phrase.targetRight() - phrase.targetLeft(), phrase.bottom() - phrase.top() + 20);
            gc.clip();
            gc.setFill(phrase.targetOpen() ? GOLD : PAPER.interpolate(GOLD, .42));
            gc.fillText(part.text(), part.left(), 0, width);
            if (phrase.targetOpen()) gc.fillRect(phrase.targetLeft(), 7,
                    phrase.targetRight() - phrase.targetLeft(), 3);
        } else if (drawGuide && phrase.sections().size() > 1) {
            double dash = 10;
            gc.setStroke(CYAN.deriveColor(0, 1, 1, .72));
            gc.setLineWidth(1.25);
            gc.strokeLine(part.left(), 8, part.left() + dash, 8);
            gc.strokeLine(part.right() - dash, 8, part.right(), 8);
        }
        gc.restore();
    }

    private static void drawSplit(GraphicsContext gc, Strike strike, double t) {
        Point2D direction = strike.end().subtract(strike.start());
        if (direction.magnitude() < 1) direction = new Point2D(1, -1);
        Point2D along = direction.normalize().multiply(3000);
        Point2D normal = new Point2D(-along.getY(), along.getX()).normalize();
        Point2D from = strike.start().subtract(along);
        Point2D to = strike.end().add(along);
        for (int side : new int[]{-1, 1}) {
            double gap = side * (15 * t + 86 * t * t);
            Point2D push = normal.multiply(gap);
            Point2D scale = normal.multiply(side * 3000);
            gc.save();
            gc.beginPath();
            gc.moveTo(from.getX() + push.getX(), from.getY() + push.getY());
            gc.lineTo(to.getX() + push.getX(), to.getY() + push.getY());
            gc.lineTo(to.getX() + push.getX() + scale.getX(), to.getY() + push.getY() + scale.getY());
            gc.lineTo(from.getX() + push.getX() + scale.getX(), from.getY() + push.getY() + scale.getY());
            gc.closePath();
            gc.clip();
            drawSection(gc, strike.phrase(), strike.section(), push.getX(), push.getY(), side * 9 * t,
                    strike.phrase().opacity() * (1 - t), false);
            gc.restore();
        }
    }

    private static void drawStrike(GraphicsContext gc, GameViewport view, Strike strike, long age) {
        double t = clamp(age / (300.0 * MILLIS));
        Color tint = switch (strike.result()) {
            case SUCCESS -> GOLD;
            case DEFLECTED -> ERROR;
            default -> CYAN;
        };
        boolean miss = strike.result() == SlashRebuttal.Strike.MISS;
        gc.save();
        if (t < 1) {
            gc.setGlobalAlpha((1 - t) * (miss ? .64 : 1));
            drawBladeTrail(gc, view, strike, tint, (miss ? 13 : 23) * (1 - t) + 3);
            if (!miss && strike.phrase() != null) drawSparks(gc, strike, tint, t);
        }
        if (strike.result() == SlashRebuttal.Strike.DEFLECTED) {
            gc.setGlobalAlpha(1 - clamp((age - 180 * MILLIS) / (340.0 * MILLIS)));
            gc.setFill(ERROR);
            gc.setFont(LABEL);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("Deflected", view.left() + view.width() / 2, 430);
        }
        gc.restore();
    }

    private static void drawBladeTrail(GraphicsContext gc, GameViewport view, Strike strike, Color tint, double width) {
        Point2D center = strike.start().midpoint(strike.end());
        Point2D axis = strike.end().subtract(strike.start()).normalize();
        double before = distanceToEdge(view, center, axis.multiply(-1));
        double after = distanceToEdge(view, center, axis);
        double inset = 18;
        Point2D start = center.subtract(axis.multiply(before - inset));
        Point2D end = center.add(axis.multiply(after - inset));
        Point2D normal = new Point2D(-axis.getY(), axis.getX());
        Point2D shoulder = start.add(end.subtract(start).multiply(.43));

        gc.setFill(tint.deriveColor(0, 1, 1, .23));
        fillBlade(gc, start, end, shoulder, normal.multiply(width));
        gc.setFill(tint.deriveColor(0, 1, 1, .8));
        fillBlade(gc, start, end, shoulder, normal.multiply(width * .45));
        gc.setFill(tint.interpolate(Color.WHITE, .80));
        fillBlade(gc, start, end, shoulder, normal.multiply(width * .16));
    }

    private static double distanceToEdge(GameViewport view, Point2D point, Point2D direction) {
        double dx = direction.getX(), dy = direction.getY();
        double xDistance = Math.abs(dx) < .0001 ? Double.POSITIVE_INFINITY
                : ((dx > 0 ? view.right() : view.left()) - point.getX()) / dx;
        double yDistance = Math.abs(dy) < .0001 ? Double.POSITIVE_INFINITY
                : ((dy > 0 ? view.bottom() : view.top()) - point.getY()) / dy;
        return Math.max(0, Math.min(xDistance, yDistance));
    }

    private static void fillBlade(GraphicsContext gc, Point2D start, Point2D end, Point2D shoulder, Point2D wing) {
        gc.fillPolygon(new double[]{start.getX(), shoulder.getX() + wing.getX(), end.getX(), shoulder.getX() - wing.getX()},
                new double[]{start.getY(), shoulder.getY() + wing.getY(), end.getY(), shoulder.getY() - wing.getY()}, 4);
    }

    private static void drawSparks(GraphicsContext gc, Strike strike, Color tint, double t) {
        Point2D path = strike.end().subtract(strike.start());
        Point2D center = strike.phrase().sectionCenter(strike.section());
        double projection = path.dotProduct(path);
        Point2D origin = projection > 0 ? strike.start().add(path.multiply(clamp(
                center.subtract(strike.start()).dotProduct(path) / projection))) : strike.start();
        double length = 8 + 18 * (1 - t);
        gc.setStroke(tint);
        gc.setLineWidth(2.2 * (1 - t) + .5);
        for (int i = 0; i < 7; i++) {
            double angle = .27 + i * .9;
            double distance = 9 + t * (32 + (i % 3) * 19);
            double x = Math.cos(angle), y = Math.sin(angle);
            gc.strokeLine(origin.getX() + x * distance, origin.getY() + y * distance,
                    origin.getX() + x * (distance + length), origin.getY() + y * (distance + length));
        }
    }

    private static void drawVerdict(GraphicsContext gc, GameViewport view, long age) {
        double a = ease(age / (150.0 * MILLIS));
        double cx = view.left() + view.width() / 2;
        gc.save();
        gc.setGlobalAlpha(a);
        gc.setFill(INK);
        gc.fillRoundRect(cx - 150, 247, 300, 67, 12, 12);
        gc.setStroke(GOLD);
        gc.setLineWidth(3);
        gc.strokeLine(cx - 129, 308, cx + 129, 308);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(TITLE);
        gc.setFill(GOLD);
        gc.fillText("Rebuttal cut", cx, 292);
        gc.restore();
    }

    private static boolean intersects(Point2D start, Point2D end, double left, double right, double top, double bottom) {
        double dx = end.getX() - start.getX(), dy = end.getY() - start.getY();
        double enter = 0, exit = 1;
        if (Math.abs(dx) < .0001) {
            if (start.getX() < left || start.getX() > right) return false;
        } else {
            double a = (left - start.getX()) / dx, b = (right - start.getX()) / dx;
            enter = Math.max(enter, Math.min(a, b));
            exit = Math.min(exit, Math.max(a, b));
        }
        if (Math.abs(dy) < .0001) {
            return enter <= exit && start.getY() >= top && start.getY() <= bottom;
        }
        double a = (top - start.getY()) / dy, b = (bottom - start.getY()) / dy;
        return Math.max(enter, Math.min(a, b)) <= Math.min(exit, Math.max(a, b));
    }

    private static double dampedShake(long age) {
        double t = clamp(age / (180.0 * MILLIS));
        return 13 * Math.sin(t * 19) * (1 - t) * (1 - t);
    }

    private static double ease(double value) {
        double t = clamp(value);
        return t * t * (3 - 2 * t);
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
