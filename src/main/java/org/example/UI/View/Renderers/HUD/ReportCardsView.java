package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.example.World.ReportCard;
import org.example.utils.PortraitLoader;

import java.util.ArrayList;
import java.util.List;

import static org.example.UI.View.Renderers.HUD.HandbookRenderer.*;

final class ReportCardsView {
    private static final Font NAME = Font.font(FACE, 36), ROW_NAME = Font.font(FACE, 22);
    private static final double BANNER = Math.clamp(UI.number("portraitHeight", 136), 120, 200);
    private static final double NOTES = HEIGHT - BANNER - 22;
    private static final Font DETAIL = Font.font(BODY.getFamily(), BODY.getSize() - 1);
    private static final int ROWS = Math.clamp((int) UI.number("rosterRows", 5), 3, 6);
    private static final double STEP = (HEIGHT + 7) / ROWS;
    private record Note(HandbookText body, Color color, double y) {}

    private List<ReportCard> roster = List.of();
    private final List<Note> notes = new ArrayList<>();
    private int selected, first;
    private Image portrait;
    private double scroll, content, width;

    void open(List<ReportCard> cards) {
        String previous = roster.isEmpty() ? "" : roster.get(selected).name();
        roster = cards;
        selected = first = 0;
        for (int i = 0; i < size(); i++) if (cards.get(i).name().equals(previous)) selected = i;
        select(selected);
    }

    int size() { return roster.size(); }
    double detailX(Layout l) { return l.x() + l.width() * Math.clamp(UI.number("rosterRatio", .32), .27, .42); }

    void move(int delta) {
        if (size() > 0) select(Math.clamp(selected + delta, 0, size() - 1));
    }

    private void select(int index) {
        if (size() == 0) return;
        selected = index;
        first = Math.clamp(first, selected - ROWS + 1, selected);
        var card = roster.get(selected);
        portrait = PortraitLoader.load(card.name(), card.pose());
        width = scroll = content = 0;
    }

    void scroll(double delta) {
        scroll = Math.clamp(scroll + delta, 0, Math.max(0, content - NOTES));
    }

    void click(Layout l, double x, double y) {
        if (x < l.x() || x > detailX(l)-18 || y < TOP || y > TOP + HEIGHT) return;
        int index = first + (int)((y-TOP) / STEP);
        if (index < size() && (y-TOP) % STEP < STEP-7) select(index);
    }

    private void note(String value, Font font, Color color, double gap) {
        if (value.isBlank()) return;
        var body = HandbookText.wrap(value, font, width - 46);
        notes.add(new Note(body, color, content + gap));
        content += gap + body.height();
    }

    private void layout(ReportCard card, double w) {
        if (width == w) return;
        width = w;
        notes.clear();
        content = 0;
        note(card.intro(), DETAIL, PAPER, 0);
        if (!card.memories().isEmpty() || card.moreMemories()) {
            note("FREE TIME   /   MEMORIES", LABEL, YELLOW, 9);
            for (var memory : card.memories()) note(memory, DETAIL, PAPER, 2);
            if (card.moreMemories()) note("Spend time together to unlock a memory.", DETAIL, MUTED, 2);
        }
        note("GIFT PREFERENCES", LABEL, YELLOW, 9);
        if (card.preferences().isEmpty()) note("No known preferences yet.", DETAIL, MUTED, 2);
        for (var gift : card.preferences()) note(gift, DETAIL, PAPER, 2);
        scroll(0);
    }

    void draw(GraphicsContext g, Layout l) {
        double x = detailX(l), w = l.right() - x;
        for (int i = first; i < Math.min(size(), first + ROWS); i++) {
            var c = roster.get(i);
            boolean active = i == selected;
            double y = TOP + (i-first)*STEP, left = l.x(), rowWidth = x-left-22;
            g.setFill(active ? YELLOW : PANEL);
            g.fillRect(left, y, rowWidth, STEP-7);
            g.setFill(active ? PINK : MUTED);
            g.fillRect(left, y, 5, STEP-7);
            text(g, c.name(), ROW_NAME, active ? INK : PAPER, left+16, y+(STEP-7)/2, rowWidth-28);
            text(g, "LV. " + c.level(), MONO, active ? INK : MUTED, left+16, y+(STEP-7)/2+21, 64);
            if (c.available()) text(g, "FREE TIME", LABEL, active ? INK : AQUA, left+89, y+(STEP-7)/2+20, rowWidth-96);
        }
        scrollBar(g, x-16, TOP, HEIGHT, size()*STEP-7, first*STEP, YELLOW);
        var card = roster.get(selected);
        layout(card, w);
        g.setFill(PANEL);
        g.fillRect(x, TOP, w, HEIGHT);
        g.setFill(PAPER);
        g.fillRect(x, TOP, w, BANNER);
        double art = Math.min(200, w * .34);
        g.setFill(YELLOW);
        g.fillRect(x, TOP, art-30, BANNER);
        slant(g, x, TOP, art-30, BANNER, 30);
        g.setFill(PINK);
        slant(g, x+art-30, TOP, 9, BANNER, 30);
        g.save();
        HandbookText.clip(g, x, TOP, art+9, BANNER);
        if (portrait != null) {
            double h = BANNER * 1.53, pw = h * portrait.getWidth() / portrait.getHeight();
            g.drawImage(portrait, x+(art-pw)/2-5, TOP+5, pw, h);
        } else text(g, "?", HEADING, INK, x+art/2-24, TOP+88, 54);
        g.restore();
        double tx = x+art+17, tw = w-art-30;
        double center = TOP + BANNER/2;
        text(g, card.role(), MONO, INK, tx, center-38, tw);
        text(g, card.name(), NAME, INK, tx, center+5, tw);
        g.setFill(INK);
        slant(g, tx, center+21, Math.min(tw-10, 178), 31, 10);
        text(g, "FRIENDSHIP   LV. " + card.level(), LABEL, YELLOW, tx+15, center+42, Math.min(157, tw-28));
        g.save();
        double y = TOP + BANNER + 11;
        HandbookText.clip(g, x, y, w, NOTES);
        for (var note : notes) note.body.draw(g, note.color, x+19, y + note.y - scroll);
        g.restore();
        scrollBar(g, l.right()-9, y, NOTES, content, scroll, YELLOW);
    }
}
