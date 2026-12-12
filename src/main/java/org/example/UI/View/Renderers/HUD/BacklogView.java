package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import org.example.Dialogue.Backlog;
import org.example.Dialogue.DialogueManager;

import java.util.ArrayList;
import java.util.List;

import static org.example.UI.View.Renderers.HUD.HandbookRenderer.*;

final class BacklogView {
    private static final Font NAME = Font.font(FACE, 21);
    private record Row(double y, double height, HandbookText body, boolean voiced) {}

    private List<Backlog.Entry> entries = List.of();
    private final List<Row> rows = new ArrayList<>();
    private int selected;
    private double width, scroll, content;

    void open(List<Backlog.Entry> lines) {
        clear();
        entries = lines;
        selected = size() - 1;
    }

    void clear() {
        entries = List.of();
        rows.clear();
        scroll = content = width = 0;
    }

    int size() { return entries.size(); }

    private double column() { return Math.min(215, width * .25); }

    private void layout(Layout l) {
        if (width == l.width()) return;
        width = l.width();
        rows.clear();
        content = 0;
        for (var entry : entries) {
            boolean voiced = DialogueManager.hasVoice(entry.voiceId());
            var body = HandbookText.wrap(entry.text(), BODY, width - column() - (voiced ? 112 : 42));
            double height = Math.max((HEIGHT - 4 * 6) / 5, body.height() + 28);
            rows.add(new Row(content, height, body, voiced));
            content += height + 6;
        }
        content = Math.max(0, content - 6);
        move(0);
    }

    void move(int delta) {
        if (entries.isEmpty()) return;
        selected = Math.clamp(selected + delta, 0, size() - 1);
        if (rows.isEmpty()) return;
        var row = rows.get(selected);
        if (row.y < scroll || row.height > HEIGHT) scroll = row.y;
        else if (row.y + row.height > scroll + HEIGHT) scroll = row.y + row.height - HEIGHT;
        scroll = Math.clamp(scroll, 0, Math.max(0, content - HEIGHT));
    }

    void scroll(double delta) {
        scroll = Math.clamp(scroll + delta, 0, Math.max(0, content - HEIGHT));
        if (rows.isEmpty()) return;
        while (selected < size()-1 && rows.get(selected).y + rows.get(selected).height <= scroll) selected++;
        while (selected > 0 && rows.get(selected).y >= scroll + HEIGHT) selected--;
    }

    boolean canReplay() {
        return !rows.isEmpty() && rows.get(selected).voiced;
    }

    void replay(DialogueManager dialogue) {
        if (canReplay()) dialogue.playVoice(entries.get(selected).voiceId());
    }

    void click(Layout l, double x, double y, int clicks, DialogueManager dialogue) {
        if (x < l.x() || x > l.right()-10 || y < TOP || y > TOP + HEIGHT) return;
        layout(l);
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            double offset = y - TOP + scroll - row.y;
            if (offset < 0 || offset > row.height) continue;
            selected = i;
            if (clicks == 2 || (x >= l.right()-93 && x <= l.right()-25
                    && Math.abs(offset - row.height/2) <= 17)) replay(dialogue);
            return;
        }
    }

    void draw(GraphicsContext g, Layout l) {
        layout(l);
        g.save();
        HandbookText.clip(g, l.x(), TOP, width, HEIGHT);
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            double y = TOP + row.y - scroll;
            if (y + row.height < TOP) continue;
            if (y > TOP + HEIGHT) break;
            boolean active = i == selected;
            g.setFill(active ? PAPER : PANEL);
            g.fillRect(l.x(), y, width-11, row.height);
            g.setFill(active ? PINK : AQUA);
            g.fillRect(l.x(), y, 5, row.height);
            double labelY = y + row.height / 2;
            text(g, String.format("%03d", i+1), MONO, active ? PINK : AQUA, l.x()+18, labelY-7, column()-32);
            text(g, entries.get(i).speaker(), NAME, active ? INK : PAPER, l.x()+18, labelY+19, column()-32);
            row.body.draw(g, active ? INK : PAPER, l.x()+column(), y + (row.height-row.body.height())/2);
            if (row.voiced) {
                double mid = y + row.height/2;
                g.setFill(AQUA);
                slant(g, l.right()-93, mid-17, 61, 34, 7);
                text(g, "PLAY", LABEL, INK, l.right()-77, mid+5, 40);
            }
        }
        g.restore();
        scrollBar(g, l.right()-4, TOP, HEIGHT, content, scroll, AQUA);
    }
}
