package org.example.UI.View.Renderers.HUD;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueManager;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.Box;
import org.example.World.GameWorld;
import org.example.World.ReportCard;

/** A modal reader. The game and its current menu remain intact underneath it. */
public final class HandbookRenderer {
    static final HudLayout UI = HudLayout.section("handbook");
    static final Color INK = color("background", "#10111c"), PAPER = color("paper", "#fffdf2"),
            YELLOW = color("reportsAccent", "#ffe82e"), AQUA = color("logAccent", "#32f3e5"),
            PINK = color("highlight", "#ff197e"), PANEL = color("panel", "#252638"), MUTED = color("muted", "#c2c3d6");
    static final String FACE = UI.asset("headingFont", "Impact");
    static final Font LABEL = Font.font(UI.asset("bodyFont", "Arial"), FontWeight.BOLD, 14),
            BODY = Font.font(UI.asset("bodyFont", "Arial"), Math.clamp(UI.number("bodySize", 18), 13, 30)),
            MONO = Font.font("Consolas", FontWeight.BOLD, 16), HEADING = Font.font(FACE, 54);
    static final double TOP = 113, HEIGHT = 411;
    private static final Font BUTTON = Font.font("Arial", FontWeight.BOLD, 15);

    private final GameWorld world;
    private final DialogueManager dialogue;
    private final ReportCardsView cards = new ReportCardsView();
    private final BacklogView log = new BacklogView();
    private boolean open, reports, canSwitch;
    private long opened;

    public HandbookRenderer(GameWorld world) {
        this.world = world;
        dialogue = world.getDialogueManager();
    }

    private static Color color(String key, String fallback) {
        try { return Color.web(UI.asset(key, fallback)); }
        catch (IllegalArgumentException | NullPointerException e) { return Color.web(fallback); }
    }

    record Layout(double x, double width) {
        static Layout fit(GameViewport view) {
            double w = Math.min(view.width() - 2 * Math.clamp(UI.number("margin", 32), 16, 48),
                    Math.max(720, UI.number("maxWidth", 1100)));
            return new Layout((GameViewport.BASE_WIDTH - w) / 2, w);
        }
        double right() { return x + width; }
        Box switchButton() { return new Box(right() - 193, 34, 193, 41); }
        Box closeButton() { return new Box(right() - 116, 548, 116, 48); }
    }

    public boolean isOpen() { return open; }

    public void open(boolean reportCards) {
        if (!open) {
            canSwitch = !dialogue.isActive() && !world.getTrialManager().isActive();
            opened = System.nanoTime();
            open = true;
        }
        dialogue.stopVoice();
        reports = reportCards && canSwitch;
        if (reports) cards.open(ReportCard.roster(world));
        else log.open(dialogue.visibleHistory());
    }

    public void close() {
        if (!open) return;
        open = false;
        dialogue.stopVoice();
        if (dialogue.isActive()) dialogue.playback().resumeAfter(System.nanoTime() - opened);
        log.clear();
    }

    public void key(KeyCode key, boolean first) {
        switch (key) {
            case ESCAPE, TAB -> { if (first) close(); }
            case R, B -> {
                if (!first) return;
                if ((key == KeyCode.R) == reports) close();
                else if (canSwitch) open(!reports);
            }
            case DOWN, S, RIGHT, D -> move(1);
            case UP, W, LEFT, A -> move(-1);
            case HOME -> move(-count());
            case END -> move(count());
            case PAGE_UP, PAGE_DOWN -> {
                int sign = key == KeyCode.PAGE_DOWN ? 1 : -1;
                if (reports) cards.scroll(sign * 145);
                else log.scroll(sign * (HEIGHT - 55));
            }
            case ENTER, SPACE -> { if (first && !reports) log.replay(dialogue); }
            default -> { }
        }
    }

    private int count() { return reports ? cards.size() : log.size(); }
    private void move(int delta) {
        if (reports) cards.move(delta);
        else log.move(delta);
    }

    public void click(GameViewport view, double x, double y, int clicks) {
        Layout l = Layout.fit(view);
        if (l.closeButton().contains(x, y)) close();
        else if (canSwitch && l.switchButton().contains(x, y)) open(!reports);
        else if (reports) cards.click(l, x, y);
        else log.click(l, x, y, clicks, dialogue);
    }

    public void wheel(GameViewport view, double x, double delta) {
        if (delta == 0) return;
        if (!reports) log.scroll(-delta);
        else if (x < cards.detailX(Layout.fit(view))) cards.move(delta < 0 ? 1 : -1);
        else cards.scroll(-delta);
    }

    public void render(GraphicsContext g, GameViewport v) {
        var l = Layout.fit(v);
        double x = l.x();
        Color accent = reports ? YELLOW : AQUA;
        g.save();
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.BASELINE);
        g.setFill(INK);
        g.fillRect(v.left(), v.top(), v.width(), v.height());
        g.setFill(Color.rgb(119, 111, 172, .10));
        for (double i = v.left(); i < v.right() + v.height(); i += 48)
            slant(g, i - v.height(), v.top(), 12, v.height(), v.height());
        g.setFill(PINK);
        slant(g, v.left() - 50, 20, x - v.left() + 398, 64, 32);
        for (int i = 0; i < 3; i++) slant(g, x + 355 + 13*i, 20, 7, 64, 32);
        String title = reports ? UI.asset("reportsTitle", "REPORT CARDS") : UI.asset("logTitle", "BACKLOG");
        g.save();
        g.translate(x, 71);
        g.transform(1, 0, -.16, 1, 0, 0);
        text(g, title, HEADING, INK, 3, 5, 328);
        text(g, title, HEADING, PAPER, 0, 0, 328);
        g.restore();
        var button = l.switchButton();
        if (canSwitch) {
            g.setFill(accent);
            slant(g, button.x(), button.y(), button.w()-13, button.h(), 13);
            text(g, reports ? "B    /    BACKLOG" : "R    /    REPORT CARDS", BUTTON, INK,
                    button.x()+20, button.y()+26, button.w()-40);
        } else text(g, "DIALOGUE   /   PAUSED", MONO, AQUA, button.x(), 60, button.w());
        if (count() == 0) {
            text(g, reports ? "No contacts yet." : "No dialogue yet.", BODY, PAPER, x+12, 290, l.width()-24);
        } else if (reports) cards.draw(g, l);
        else log.draw(g, l);
        g.setFill(INK);
        g.fillRect(v.left(), 546, v.width(), v.bottom()-546);
        g.setFill(accent);
        g.fillRect(v.left(), 546, v.width(), 3);
        if (count() > 0) {
            String hint = reports ? "↑ ↓   Select     /     Wheel or PgUp · PgDn   Read notes"
                    : "↑ ↓   Select     /     Wheel   Scroll     /     Home · End   Jump";
            if (!reports && log.canReplay()) hint = "↑ ↓   Select     /     Wheel   Scroll     /     Enter   Replay voice";
            text(g, hint, LABEL, PAPER, x, 578, l.width() - 135);
        }
        text(g, "ESC   Close", BUTTON, accent, l.closeButton().x()+17, 578, 99);
        g.restore();
    }

    static void text(GraphicsContext g, String value, Font font, Color color, double x, double y, double w) {
        g.setFont(font);
        g.setFill(color);
        g.fillText(value, x, y, w);
    }

    static void slant(GraphicsContext g, double x, double y, double width, double height, double offset) {
        g.fillPolygon(new double[]{x+offset, x+width+offset, x+width, x},
                new double[]{y, y, y+height, y+height}, 4);
    }

    static void scrollBar(GraphicsContext g, double x, double y, double h, double content, double scroll, Color color) {
        if (content <= h) return;
        double thumb = Math.max(16, h*h/content);
        g.setFill(MUTED);
        g.fillRect(x, y, 4, h);
        g.setFill(color);
        g.fillRect(x, y+(h-thumb)*scroll/(content-h), 4, thumb);
    }
}
