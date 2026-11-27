package org.example.Trial;

import java.util.List;

/** Panels are listed in display order; their one-based sequence numbers describe the solution. */
public final class ClosingArgument {
    public record Panel(int sequence, String caption, String art) {}

    private final List<Panel> panels;
    private int placed;
    private int selected;

    public ClosingArgument(List<Panel> panels) {
        if (panels == null || panels.size() != 3 || panels.stream().anyMatch(panel -> panel == null
                || panel.sequence() < 1 || panel.sequence() > 3 || panel.caption() == null
                || panel.caption().isBlank() || panel.art() == null || panel.art().isBlank())
                || panels.stream().map(Panel::sequence).distinct().count() != 3) {
            throw new IllegalArgumentException("Expected three panels with unique sequence numbers, captions and art");
        }
        this.panels = List.copyOf(panels);
    }

    public List<Panel> panels() { return panels; }
    public int selected() { return selected; }
    public int placed() { return placed; }
    public boolean finished() { return placed == panels.size(); }

    public void move(int direction) {
        if (finished()) return;
        do {
            selected = Math.floorMod(selected + direction, panels.size());
        } while (panels.get(selected).sequence() <= placed);
    }

    public boolean place() {
        if (finished() || panels.get(selected).sequence() != placed + 1) return false;
        placed++;
        move(1);
        return true;
    }
}
