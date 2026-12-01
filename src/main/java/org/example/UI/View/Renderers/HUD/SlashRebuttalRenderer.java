package org.example.UI.View.Renderers.HUD;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueLine;
import org.example.Dialogue.DialoguePlayback;
import org.example.States.DialogueType;
import org.example.Trial.SlashRebuttal;
import org.example.UI.View.GameViewport;
import org.example.World.GameWorld;
import org.example.utils.ImageLoader;
import org.example.utils.PortraitLoader;
import java.util.HashMap;
import java.util.Map;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;

public final class SlashRebuttalRenderer {
    public record Hit(int section, boolean target) {}

    private static final HudLayout LAYOUT = HudLayout.section("rebuttal");
    private static final Color INK = Color.web("#140f1d");
    private static final Color PAPER = Color.web("#fff4e9");
    private static final Color CYAN = Color.web("#95c9f1");
    private static final Color GOLD = Color.web("#f4bd47");
    private static final Color ERROR = Color.web("#ed6a7b");
    private static final Color RIVAL = Color.web("#ec9aaf");
    private static final Font TITLE = Font.font("Impact", 29);
    private static final Font PHRASE = Font.font("Arial", FontWeight.EXTRA_BOLD, LAYOUT.number("lineFontSize", 34));
    private static final Font REPLY = Font.font("Arial", FontWeight.BOLD, 24);
    private static final Font SMALL = Font.font("Arial", FontWeight.BOLD, 14);
    private static final Font LABEL = Font.font("Arial", FontWeight.BOLD, 17);
    private static final long MILLIS = 1_000_000L;
    private static final long SWING_LOCK = 185 * MILLIS;
    private static final long CUT_HOLD = 300 * MILLIS;
    private static final long FINISH_HOLD = 840 * MILLIS;
    private static final double TRAY_HEIGHT = LAYOUT.number("trayHeight", 78);
    private static final Pattern WORD = Pattern.compile("(?U)\\S+");

    private static Phrase frame;
    private static RebuttalBlade.Stroke blade;
    private static Strike effect;
    private static final Deque<Strike> fragments = new ArrayDeque<>();
    private static Hit pendingHit = new Hit(-1, false);
    private static SlashRebuttal board;
    private static final DialoguePlayback replyPlayback = new DialoguePlayback(true);
    private static int replyRound = -1;
    private static double barrierX = GameViewport.BASE_WIDTH * .5;
    private static long barrierFrame, boardStarted, replyStarted;
    private static final Map<String, Image> EVIDENCE_IMAGES = new HashMap<>();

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
        }
        long age = effect == null ? Long.MAX_VALUE : now - effect.time();
        boolean impact = effect != null && age < 160 * MILLIS && effect.result() != SlashRebuttal.Strike.MISS;
        updateBarrier(round, view, now, impact);
        boolean finishing = round.isFinished();
        boolean hold = effect != null && effect.result() == SlashRebuttal.Strike.CUT && age < CUT_HOLD;
        String interlude = hold ? null : round.getInterlude();
        SlashRebuttal.Line speaker = (hold || interlude != null) && effect != null && effect.phrase() != null
                ? effect.phrase().line() : round.getCurrentLine();

        gc.save();
        gc.setTextAlign(TextAlignment.LEFT);
        if (interlude != null && replyRound != round.getRoundIndex()) {
            replyRound = round.getRoundIndex();
            replyStarted = now;
            replyPlayback.begin(new DialogueLine(world.getPlayer().getName(), null, interlude, DialogueType.SPEECH));
        }
        double focus = interlude == null ? 0 : ease((now - replyStarted) / (210.0 * MILLIS));
        drawArena(gc, world, view, speaker, focus, impact);
        drawHeader(gc, view, round);
        drawTray(gc, world, view, interlude != null, round.getRoundIndex() == 0 && now - boardStarted < 8_000 * MILLIS);

        double recoil = effect != null && effect.result() == SlashRebuttal.Strike.DEFLECTED ? dampedShake(age) : 0;
        frame = hold || finishing || interlude != null ? null : measure(gc, view, round, recoil);
        boolean aiming = frame != null && blade != null && !isStrikeAnimating(round, now);
        if (aiming) drawOrbit(gc, blade);
        Hit preview = aiming ? findHit(round, blade) : new Hit(-1, false);
        if (frame != null) drawPhrase(gc, frame, preview);
        if (aiming) drawBladeLine(gc, blade, preview);
        fragments.removeIf(strike -> strike.round() != round || now - strike.time() >= 320 * MILLIS);
        for (Strike strike : fragments) {
            drawSplit(gc, strike, clamp((now - strike.time()) / (320.0 * MILLIS)));
        }

        if (effect != null && age < 520 * MILLIS) {
            drawStrike(gc, view, effect, age);
        }
        if (finishing) drawVerdict(gc, view, age);
        if (interlude != null) {
            drawReply(gc, world, view, now);
        }
        gc.restore();
    }

    public static boolean advanceReply(SlashRebuttal round, long now) {
        return board == round && replyRound == round.getRoundIndex() && replyPlayback.advance(now);
    }

    public static void setBlade(RebuttalBlade.Stroke stroke) {
        blade = stroke;
    }

    public static Hit hit(SlashRebuttal round, RebuttalBlade.Stroke stroke) {
        pendingHit = findHit(round, stroke);
        return pendingHit;
    }

    private static Hit findHit(SlashRebuttal round, RebuttalBlade.Stroke stroke) {
        if (stroke == null || frame == null || frame.round() != round || round.getInterlude() != null
                || frame.line() != round.getCurrentLine()
                || frame.opacity() < .4) return new Hit(-1, false);
        Point2D from = frame.local(stroke.from());
        Point2D to = frame.local(stroke.to());
        if (frame.targetOpen() && intersects(from, to, frame.targetLeft() - 4, frame.targetRight() + 4,
                frame.top() - 5, frame.bottom() + 5)) {
            return new Hit(0, true);
        }
        int nearest = -1;
        double distance = Double.POSITIVE_INFINITY;
        Point2D handle = frame.local(stroke.handle());
        for (int index = 0; index < frame.sections().size(); index++) {
            Section part = frame.sections().get(index);
            if (part.cut() || !intersects(from, to, part.left() - 4, part.right() + 4,
                    frame.top() - 5, frame.bottom() + 5)) continue;
            double away = Math.abs(handle.getX() - (part.left() + part.right()) * .5);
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
        blade = null;
        pendingHit = new Hit(-1, false);
    }

    private static Phrase measure(GraphicsContext gc, GameViewport view, SlashRebuttal round, double recoil) {
        SlashRebuttal.Line line = round.getCurrentLine();
        if (line == null) return null;
        gc.setFont(PHRASE);
        Bounds bounds = CanvasText.bounds(gc, line.text());
        double width = Math.min(bounds.getWidth(), LAYOUT.number("lineMaxWidth", 610));
        double textScale = width / Math.max(1, bounds.getWidth());
        double p = round.getLineProgress();
        int lane = round.getLineIndex() % 3;
        double direction = round.getLineIndex() % 2 == 0 ? 1 : -1;
        double x = LAYOUT.number("lineCenterX", view.left() + view.width() * .5)
                + direction * (2 * p - 1) * LAYOUT.number("lineHorizontalTravel", 94) + recoil;
        double y = LAYOUT.number("lineCenterY", 306) + (lane - 1) * LAYOUT.number("lineLaneGap", 52)
                + direction * (p - .5) * LAYOUT.number("lineVerticalTravel", 47);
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

    private static void updateBarrier(SlashRebuttal round, GameViewport view, long now, boolean impact) {
        double center = LAYOUT.number("dividerCenterX", view.left() + view.width() / 2);
        if (board != round) {
            board = round;
            replyRound = -1;
            boardStarted = now;
            barrierX = center;
            barrierFrame = now;
        }
        double travel = Math.min(LAYOUT.number("dividerMaxTravel", 166), view.width() * .18);
        double target = center - round.getAdvantage() * travel;
        double elapsed = Math.max(0, Math.min(200 * MILLIS, now - barrierFrame));
        barrierX += (target - barrierX) * (1 - Math.exp(-elapsed / ((impact ? 42.0 : 125.0) * MILLIS)));
        barrierFrame = now;
    }

    private static void drawArena(GraphicsContext gc, GameWorld world, GameViewport view, SlashRebuttal.Line line,
                                  double focus, boolean impact) {
        double top = view.top();
        double bottom = view.bottom() - TRAY_HEIGHT;
        double centerY = top + (bottom - top) * .49;
        double[] seamX = {barrierX - 22, barrierX - 5, barrierX + 7, barrierX + 22};
        double[] seamY = {top, centerY - 13, centerY + 13, bottom};
        drawArenaSide(gc, view, seamX, seamY, true, world.getPlayer().getName(), focus > 0 ? "excited" : "happy",
                .90 + .10 * focus, focus);
        String opponent = line == null ? null : line.speaker();
        String poseId = line == null ? null : line.poseId();
        drawArenaSide(gc, view, seamX, seamY, false, opponent, poseId, .97 - .39 * focus, 0);

        gc.setStroke(INK);
        gc.setLineWidth(7);
        gc.strokePolyline(seamX, seamY, seamX.length);
        gc.setStroke(GOLD.deriveColor(0, .75, .78, .95));
        gc.setLineWidth(impact ? 3.5 : 2);
        gc.strokePolyline(seamX, seamY, seamX.length);
        gc.setFill(GOLD);
        gc.fillPolygon(new double[]{barrierX - 5, barrierX + 10, barrierX + 5, barrierX - 10},
                new double[]{centerY - 13, centerY - 13, centerY + 13, centerY + 13}, 4);
    }

    private static void drawArenaSide(GraphicsContext gc, GameViewport view, double[] seamX, double[] seamY,
                                      boolean playerSide, String speaker, String poseId, double opacity, double focus) {
        double edge = playerSide ? view.left() : view.right();
        double top = view.top(), height = view.height();
        double bottom = seamY[seamY.length - 1];
        double[] polygonX = {edge, seamX[0], seamX[1], seamX[2], seamX[3], edge};
        double[] polygonY = {top, seamY[0], seamY[1], seamY[2], bottom, bottom};
        gc.setFill(playerSide ? Color.web("#202947", .75) : Color.web("#47202e", .75));
        gc.fillPolygon(polygonX, polygonY, polygonX.length);

        double left = playerSide ? edge : barrierX + 24;
        double right = playerSide ? barrierX - 24 : edge;
        gc.setFill(INK.deriveColor(0, 1, 1, .30));
        for (int column = 0; column < 6; column++) {
            double x = edge + (playerSide ? 1 : -1) * (13 + column * 9);
            double dot = 5.2 - .65 * column;
            for (double y = top + 16 + (column % 2) * 6; y < bottom - 12; y += 13) {
                gc.fillOval(x, y, dot, dot);
            }
        }

        Image image = PortraitLoader.load(speaker, poseId == null ? "happy" : poseId);
        if (image != null && image.getHeight() > 0) {
            double maxHeight = LAYOUT.number("portraitMaxHeight", 485) + 24 * focus;
            double heightLimit = height * (LAYOUT.number("portraitHeightRatio", .74) + .10 * focus);
            double widthLimit = (right - left - 20 + 12 * focus) * image.getHeight() / image.getWidth();
            double h = Math.min(maxHeight, Math.min(heightLimit, widthLimit));
            double w = h * image.getWidth() / image.getHeight();
            double center = (left + right) / 2;
            gc.save();
            gc.setGlobalAlpha(opacity);
            gc.drawImage(image, center - w * .5, bottom - h + 4, w, h);
            gc.restore();
        }
        if (speaker != null) {
            gc.setFont(LABEL);
            gc.setTextAlign(TextAlignment.CENTER);
            double center = (left + right) / 2;
            double width = Math.min(CanvasText.bounds(gc, speaker).getWidth() + 26, right - left);
            gc.setFill(INK.deriveColor(0, 1, 1, .91));
            gc.fillRect(center - width / 2, bottom - 30, width, 24);
            gc.setFill(playerSide ? CYAN : RIVAL);
            gc.fillText(speaker, center, bottom - 13, width - 16);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private static void drawHeader(GraphicsContext gc, GameViewport view, SlashRebuttal round) {
        double x = view.left() + view.width() / 2;
        double y = view.top() + LAYOUT.number("roundBadgeTopInset", 29);
        double halfWidth = LAYOUT.number("roundBadgeWidth", 144) / 2;
        double height = LAYOUT.number("roundBadgeHeight", 38);
        gc.setFill(INK);
        gc.fillPolygon(new double[]{x - halfWidth + 9, x + halfWidth, x + halfWidth - 10, x - halfWidth},
                new double[]{y, y, y + height, y + height}, 4);
        gc.setFill(PAPER);
        gc.setFont(SMALL);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("ROUND " + (round.getRoundIndex() + 1) + " / " + round.getRoundCount(), x, y + height * 16 / 38);
        int count = Math.min(round.getLineCount(), 9);
        int first = Math.max(0, round.getLineIndex() - count + 1);
        for (int slot = 0; slot < count; slot++) {
            int index = first + slot;
            gc.setFill(index < round.getLineIndex() || round.getInterlude() != null || round.isFinished() ? CYAN
                    : index == round.getLineIndex() ? GOLD : Color.web("#826b83"));
            gc.fillRect(x - count * 6 + slot * 12, y + height * 24 / 38, 8, 3);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawTray(GraphicsContext gc, GameWorld world, GameViewport view, boolean replying, boolean hints) {
        double left = view.left(), bottom = view.bottom();
        double panel = Math.min(LAYOUT.number("evidenceMaxWidth", 330), view.width() * .43);
        gc.setFill(INK);
        gc.fillRect(left, bottom - TRAY_HEIGHT, view.width(), TRAY_HEIGHT);
        if (replying) return;
        double inset = LAYOUT.number("evidenceSideInset", 29);
        double height = LAYOUT.number("evidenceHeight", 47);
        double x = left + inset, y = bottom - LAYOUT.number("evidenceBottomInset", 14) - height;
        gc.setFill(Color.web("#28202f"));
        gc.fillPolygon(new double[]{x, x + panel, x + panel - 12, x}, new double[]{y, y, y + height, y + height}, 4);
        gc.setFill(GOLD);
        gc.fillRect(x, y, 3, height);
        var evidence = world.getTrialManager().getSelectedTruthBullet();
        if (evidence != null && evidence.getImage() != null && !evidence.getImage().isBlank()) {
            Image icon = EVIDENCE_IMAGES.computeIfAbsent(evidence.getImage(), ImageLoader::load);
            if (icon.getWidth() > 0 && icon.getHeight() > 0) {
                double scale = Math.min(45 / icon.getWidth(), 33 / icon.getHeight());
                double w = icon.getWidth() * scale, h = icon.getHeight() * scale;
                gc.drawImage(icon, x + 29 - w / 2, y + (height - 1) / 2 - h / 2, w, h);
            }
        }
        gc.setFill(PAPER);
        gc.setFont(LABEL);
        gc.fillText(evidence == null ? "No evidence equipped" : evidence.getTitle(), x + 60, y + height - 18, panel - 78);
        if (hints) {
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.setFont(SMALL);
            gc.fillText("Click / Space   Slash    ·    Right click   Evidence cut", view.right() - inset, y + 19);
            gc.setFill(CYAN);
            gc.fillText("Tab   Switch evidence    ·    E   Case File", view.right() - inset, y + 41);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private static void drawReply(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        double w = Math.min(LAYOUT.number("replyMaxWidth", 710), view.width() - 2 * LAYOUT.number("replySideInset", 39));
        double x = (GameViewport.BASE_WIDTH - w) / 2;
        double height = LAYOUT.number("replyHeight", 151);
        double y = view.bottom() - LAYOUT.number("replyBottomInset", 74) - height;
        double[] xs = {x, x + w, x + w, x + w - 13, x};
        double[] ys = {y, y, y + height - 13, y + height, y + height};
        gc.setFill(INK.deriveColor(0, 1, 1, .96));
        gc.fillPolygon(xs, ys, xs.length);
        gc.setStroke(CYAN);
        gc.setLineWidth(1.5);
        gc.strokePolygon(xs, ys, xs.length);
        gc.setFill(CYAN);
        gc.fillRect(x + 19, y + 18, 4, 18);
        gc.setFont(LABEL);
        gc.fillText(world.getPlayer().getName(), x + 32, y + 32, w - 56);
        gc.setFont(REPLY);
        gc.setFill(PAPER);
        replyPlayback.draw(gc, x + 24, y + 45, w - 48, height - 82, now);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(SMALL);
        gc.setFill(CYAN);
        gc.fillText("Enter / Click   Continue", x + w - 24, y + height - 21);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawPhrase(GraphicsContext gc, Phrase phrase, Hit preview) {
        for (int i = 0; i < phrase.sections().size(); i++) {
            if (!phrase.sections().get(i).cut()) drawSection(gc, phrase, i, 0, 0, 0, phrase.opacity(), true, preview.section() == i);
        }
    }

    private static void drawOrbit(GraphicsContext gc, RebuttalBlade.Stroke stroke) {
        Point2D center = stroke.center();
        double r = stroke.radius();
        double x = center.getX() - r, y = center.getY() - r;
        gc.save();
        gc.setStroke(INK.deriveColor(0, 1, 1, .65));
        gc.setLineWidth(3);
        gc.strokeOval(x, y, r * 2, r * 2);
        gc.setStroke(CYAN.deriveColor(0, 1, 1, .30));
        gc.setLineWidth(1.3);
        gc.strokeOval(x, y, r * 2, r * 2);
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            Point2D axis = new Point2D(Math.cos(angle), Math.sin(angle));
            Point2D inner = center.add(axis.multiply(r - 4));
            Point2D outer = center.add(axis.multiply(r + 4));
            gc.strokeLine(inner.getX(), inner.getY(), outer.getX(), outer.getY());
        }
        gc.restore();
    }

    private static void drawBladeLine(GraphicsContext gc, RebuttalBlade.Stroke stroke, Hit preview) {
        Point2D from = stroke.from(), to = stroke.to();
        Point2D center = stroke.center(), handle = stroke.handle();
        Color tint = preview.target() ? GOLD : preview.section() >= 0 ? PAPER : CYAN;
        gc.save();
        gc.setStroke(INK.deriveColor(0, 1, 1, .76));
        gc.setLineWidth(3.2);
        gc.strokeLine(from.getX(), from.getY(), to.getX(), to.getY());
        gc.setStroke(tint.deriveColor(0, 1, 1, .91));
        gc.setLineWidth(1.5);
        gc.setLineDashes(3.0, 4.0);
        gc.strokeLine(from.getX(), from.getY(), to.getX(), to.getY());
        gc.setLineDashes();
        gc.setFill(tint);
        gc.fillOval(center.getX() - 2.5, center.getY() - 2.5, 5, 5);

        gc.translate(handle.getX(), handle.getY());
        Point2D axis = handle.subtract(center);
        gc.rotate(Math.toDegrees(Math.atan2(axis.getY(), axis.getX())));
        double[] hx = {-13, 0, 13, 0};
        double[] hy = {0, -7, 0, 7};
        gc.setFill(INK);
        gc.fillPolygon(hx, hy, hx.length);
        gc.setStroke(tint);
        gc.setLineWidth(1.8);
        gc.strokePolygon(hx, hy, hx.length);
        gc.setFill(tint);
        gc.fillRect(-2, -2, 4, 4);
        gc.restore();
    }

    private static void drawSection(GraphicsContext gc, Phrase phrase, int index, double dx, double dy, double tilt,
                                    double alpha, boolean drawGuide, boolean aimed) {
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
        if (aimed && !phrase.line().isWeakPoint()) {
            gc.setFill(Color.web("#242c44", .92));
            gc.fillRect(part.left() - 5, phrase.top() + 4, width + 10, phrase.bottom() - phrase.top() - 4);
            gc.setFill(CYAN);
        }
        gc.strokeText(part.text(), part.left(), 0, width);
        gc.fillText(part.text(), part.left(), 0, width);
        if (phrase.line().isWeakPoint()) {
            gc.beginPath();
            gc.rect(phrase.targetLeft(), phrase.top() - 10,
                    phrase.targetRight() - phrase.targetLeft(), phrase.bottom() - phrase.top() + 20);
            gc.clip();
            gc.setFill(phrase.targetOpen() ? (aimed ? GOLD.interpolate(PAPER, .25) : GOLD) : PAPER.interpolate(GOLD, .42));
            gc.fillText(part.text(), part.left(), 0, width);
            if (phrase.targetOpen()) gc.fillRect(phrase.targetLeft(), 7,
                    phrase.targetRight() - phrase.targetLeft(), 3);
        } else if (drawGuide && phrase.sections().size() > 1) {
            double dash = 10;
            gc.setStroke(CYAN.deriveColor(0, .6, 1, .64));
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
                    strike.phrase().opacity() * (1 - t), false, false);
            gc.restore();
        }
    }

    private static void drawStrike(GraphicsContext gc, GameViewport view, Strike strike, long age) {
        double t = clamp(age / (200.0 * MILLIS));
        Color tint = switch (strike.result()) {
            case SUCCESS -> GOLD;
            case DEFLECTED -> ERROR;
            default -> CYAN;
        };
        boolean miss = strike.result() == SlashRebuttal.Strike.MISS;
        gc.save();
        if (t < 1) {
            gc.setGlobalAlpha((1 - t) * (miss ? .64 : 1));
            drawBladeTrail(gc, strike, tint, (miss ? 6 : 12) * (1 - t) + 1);
            if (!miss && strike.phrase() != null) drawSparks(gc, strike, tint, t);
        }
        if (strike.result() == SlashRebuttal.Strike.DEFLECTED) {
            gc.setGlobalAlpha(1 - clamp((age - 180 * MILLIS) / (340.0 * MILLIS)));
            gc.setFill(ERROR);
            gc.setFont(LABEL);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("Deflected", view.left() + view.width() / 2, LAYOUT.number("deflectedY", 430));
        }
        gc.restore();
    }

    private static void drawBladeTrail(GraphicsContext gc, Strike strike, Color tint, double width) {
        Point2D start = strike.start(), end = strike.end();
        Point2D axis = end.subtract(start).normalize();
        Point2D normal = new Point2D(-axis.getY(), axis.getX());
        Point2D shoulder = start.midpoint(end);

        gc.setFill(tint.deriveColor(0, 1, 1, .5));
        fillBlade(gc, start, end, shoulder, normal.multiply(width));
        gc.setFill(PAPER);
        fillBlade(gc, start, end, shoulder, normal.multiply(width * .24));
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
        double y = LAYOUT.number("verdictTop", 249);
        double halfWidth = LAYOUT.number("verdictWidth", 334) / 2;
        double height = LAYOUT.number("verdictHeight", 60);
        gc.save();
        gc.setGlobalAlpha(a);
        gc.setFill(INK);
        gc.fillPolygon(new double[]{cx - halfWidth + 17, cx + halfWidth - 5, cx + halfWidth - 22, cx - halfWidth},
                new double[]{y, y, y + height, y + height}, 4);
        gc.setStroke(GOLD);
        gc.setLineWidth(3);
        gc.strokeLine(cx - halfWidth + 38, y + height - 1, cx + halfWidth - 38, y + height - 1);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(TITLE);
        gc.setFill(GOLD);
        gc.fillText("REBUTTAL CUT", cx, y + height * 2 / 3);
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
