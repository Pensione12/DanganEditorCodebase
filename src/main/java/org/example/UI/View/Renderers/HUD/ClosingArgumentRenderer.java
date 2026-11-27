package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import org.example.Trial.ClosingArgument;
import org.example.Trial.TrialManager;
import org.example.UI.View.GameViewport;
import org.example.utils.ImageLoader;

import java.util.HashMap;
import java.util.Map;

final class ClosingArgumentRenderer {
    private static final Color INK = Color.web("#16101e");
    private static final Color PAPER = Color.web("#fff8df");
    private static final Color PINK = Color.web("#ff287e");
    private static final long MILLIS = 1_000_000L;
    private static final long CARD_MOVE = 340 * MILLIS;
    private static final long REJECT_PULSE = 340 * MILLIS;
    private static final Map<String, Image> ART = new HashMap<>();

    private static ClosingArgument currentPuzzle;
    private static int displayedPlaced;
    private static int previousPlaced;
    private static int displayedHealth;
    private static long openedAt;
    private static long placedAt;
    private static long rejectedAt;

    private ClosingArgumentRenderer() {}

    static void render(GraphicsContext gc, GameViewport v, TrialManager trial, long now) {
        ClosingArgument puzzle = trial.getClosingArgument();
        if (puzzle != currentPuzzle) {
            currentPuzzle = puzzle;
            displayedPlaced = previousPlaced = puzzle.placed();
            displayedHealth = trial.getHealth();
            openedAt = now;
            placedAt = now - CARD_MOVE;
            rejectedAt = now - REJECT_PULSE;
        }
        if (puzzle.placed() != displayedPlaced) {
            previousPlaced = displayedPlaced;
            displayedPlaced = puzzle.placed();
            placedAt = now;
        }
        if (trial.wasWrongPanel() && trial.getHealth() < displayedHealth) {
            rejectedAt = now;
        }
        displayedHealth = trial.getHealth();

        boolean stacked = v.height() >= v.width();
        double width = Math.min(v.width() - 76, stacked ? 760 : 1190);
        double left = (GameViewport.BASE_WIDTH - width) / 2;
        double cardH = stacked ? Math.min(240, (v.height() - 340) / 3) : Math.min(322, v.height() - 300);
        double cardW = stacked ? width : (width - 36) / 3;
        double totalH = stacked ? 3 * cardH + 32 : cardH;
        double top = 300 - totalH / 2 + 12;

        gc.save();
        gc.setFill(PAPER);
        gc.fillRect(v.left(), v.top(), v.width(), v.height());
        gc.setFill(INK);
        gc.fillRect(left, top - 27, width, 3);
        gc.setFont(Font.font("Impact", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 49));
        gc.fillText("Closing Argument", left, top - 40, width - 160);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.setFill(INK);
        gc.fillText("LIFE  " + trial.getHealth() + " / " + trial.getMaxHealth(),
                left + width - 132, top - 41);
        gc.setFill(INK);
        gc.fillText("TIME  " + trial.getTimeLeft(), left + width - 132, top - 5);

        double move = 1 - Math.pow(1 - progress(now - placedAt, CARD_MOVE), 3);
        double rejection = trial.wasWrongPanel() ? progress(now - rejectedAt, REJECT_PULSE) : 1;
        int unplaced = displayedPlaced;
        int previouslyUnplaced = previousPlaced;
        for (int i = 0; i < puzzle.panels().size(); i++) {
            var panel = puzzle.panels().get(i);
            boolean locked = panel.sequence() <= displayedPlaced;
            boolean wasLocked = panel.sequence() <= previousPlaced;
            int slot = locked ? panel.sequence() - 1 : unplaced++;
            int previousSlot = wasLocked ? panel.sequence() - 1 : previouslyUnplaced++;
            double motion = previousSlot + (slot - previousSlot) * move;
            boolean selected = !locked && i == puzzle.selected();
            double settle = progress(now - openedAt - i * 24 * MILLIS, 185 * MILLIS);
            double shake = selected ? Math.sin(rejection * Math.PI * 6) * (1 - rejection) * 11 : 0;
            double x = left + (stacked ? 0 : motion * (cardW + 18)) + shake;
            double y = top + (stacked ? motion * (cardH + 16) : 0) + (1 - settle) * 9;
            double glow = locked && !wasLocked ? 1 - move : 0;

            gc.save();
            gc.setGlobalAlpha(.76 + settle * .24);
            gc.translate(x + cardW / 2, y + cardH / 2);
            gc.rotate(stacked ? 0 : (motion - 1) * 1.15);
            gc.translate(-x - cardW / 2, -y - cardH / 2);
            drawPanel(gc, panel, x, y, cardW, cardH, stacked, locked, selected);
            if (glow > 0) {
                gc.setStroke(Color.color(1, .83, .29, glow * .85));
                gc.setLineWidth(3 + glow * 3);
                gc.strokeRect(x - 3, y - 3, cardW + 6, cardH + 6);
            }
            gc.restore();
        }

        double foot = top + totalH + 41;
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 21));
        gc.setFill(trial.wasWrongPanel() ? Color.DARKRED : INK);
        String prompt = puzzle.finished() ? "CASE RECONSTRUCTED" : "What happened "
                + switch (puzzle.placed()) { case 0 -> "first?"; case 1 -> "next?"; default -> "last?"; };
        gc.fillText(trial.wasWrongPanel() ? "That panel belongs later. Try again." : prompt, left, foot);
        gc.setFill(INK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        String controls = stacked ? "↑  ↓" : "←  →";
        gc.fillText(puzzle.finished() ? "ENTER   Conclude" : controls + "   Select a panel       ENTER   Place it",
                left, foot + 28);
        gc.restore();
    }

    private static double progress(long elapsed, long duration) {
        return Math.max(0, Math.min(1, elapsed / (double) duration));
    }

    private static void drawPanel(GraphicsContext gc, ClosingArgument.Panel panel, double x, double y,
                                  double w, double h, boolean stacked, boolean locked, boolean selected) {
        Color border = selected ? PINK : INK;
        gc.setFill(Color.BLACK);
        gc.fillRect(x + 3, y + 4, w, h);
        gc.setFill(border);
        gc.fillRect(x - 2, y - 2, w + 4, h + 4);
        gc.setFill(PAPER);
        gc.fillRect(x + 3, y + 3, w - 6, h - 6);
        double artW = stacked ? w * .48 : w - 10;
        double artH = stacked ? h - 10 : h - 78;
        double ax = x + 5, ay = y + 5;
        gc.save();
        gc.beginPath();
        gc.rect(ax, ay, artW, artH);
        gc.clip();
        gc.setFill(locked ? Color.web("#b9a17a") : Color.web("#8e829e"));
        gc.fillRect(ax, ay, artW, artH);
        gc.setStroke(Color.rgb(22, 14, 31, .28));
        gc.setLineWidth(2);
        for (double stripe = -artH; stripe < artW; stripe += 15) {
            gc.strokeLine(ax + stripe, ay + artH, ax + stripe + artH, ay);
        }
        Image image = ART.computeIfAbsent(panel.art(), ImageLoader::load);
        boolean icon = image.getWidth() <= 32;
        double zoom = icon ? Math.min(artW, artH) * .65 / image.getWidth()
                : Math.max(artW / image.getWidth(), artH / image.getHeight());
        double iw = image.getWidth() * zoom, ih = image.getHeight() * zoom;
        gc.setImageSmoothing(!icon);
        double artY = !icon && image.getHeight() > image.getWidth() ? ay : ay + (artH - ih) / 2;
        gc.drawImage(image, ax + (artW - iw) / 2, artY, iw, ih);
        gc.restore();
        if (locked) {
            gc.setFill(INK);
            gc.fillRect(ax, ay, 30, 26);
            gc.setFill(PAPER);
            gc.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
            gc.fillText(Integer.toString(panel.sequence()), ax + 8, ay + 20);
        }
        double cx = stacked ? ax + artW + 18 : x + 13;
        double cy = stacked ? y + h / 2 : ay + artH + 28;
        gc.setFill(INK);
        gc.setFont(Font.font("Georgia", FontPosture.ITALIC, 18));
        CanvasText.wrap(gc, panel.caption(), cx, cy, x + w - cx - 12, 22);
    }
}
