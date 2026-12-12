package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueLine;
import org.example.States.DialogueType;
import org.example.UI.View.GameViewport;
import org.example.World.GameWorld;
import org.example.utils.PortraitLoader;

import java.util.Objects;

/** Draws the speaker portrait, dialogue box and animated text outside trial. */
public class DialogueHUDRenderer {
    private static final HudLayout LAYOUT = HudLayout.section("dialogue");
    private static final Image FRAME = LAYOUT.image("frameImage", "/GameAssets/HUD/dialogue_hud.png");
    private static final Image PANEL = LAYOUT.image("panelImage", null);

    private static DialogueLine lastLine;
    private static long speakerEntered;

    public static void render(GraphicsContext gc, GameWorld world, GameViewport view) {
        var dialogue = world.getDialogueManager();
        if (!dialogue.isActive()) {
            lastLine = null;
            return;
        }

        DialogueLine line = dialogue.getCurrentLine();
        if (line == null) return;

        long now = System.nanoTime();
        if (line != lastLine) {
            if (lastLine == null || !Objects.equals(line.getSpeaker(), lastLine.getSpeaker())) {
                speakerEntered = now;
            }
            lastLine = line;
        }

        drawPortrait(gc, view, line, now);
        drawBox(gc, view);
        if (line.getType() != DialogueType.NARRATION) drawSpeakerName(gc, line, view);

        gc.setFill(getDialogueColor(line.getType()));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("textFontSize", 22)));
        double left = view.left() + LAYOUT.number("textLeft", 100);
        double width = view.right() - LAYOUT.number("textRight", 112) - left;
        boolean complete = dialogue.playback().draw(gc, left, view.bottom() - LAYOUT.number("textBottom", 109),
                width, LAYOUT.number("textHeight", 70), now);
        if (dialogue.pendingChoice() != null) {
            DialogueChoiceRenderer.render(gc, view, dialogue);
        } else if (complete) {
            gc.save();
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.setFill(getDialogueColor(DialogueType.HELP));
            gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("hintFontSize", 14)));
            gc.fillText("ENTER · F AUTO · B LOG", view.right() - LAYOUT.number("hintRight", 112),
                    view.bottom() - LAYOUT.number("hintBottom", 24));
            gc.restore();
        }
    }

    private static void drawPortrait(GraphicsContext gc, GameViewport view, DialogueLine line, long now) {
        Image portrait = PortraitLoader.load(line.getSpeaker(), line.getPoseId());
        if (portrait == null) return;

        double duration = LAYOUT.number("portraitEntranceMs", 140) * 1_000_000;
        double entrance = duration <= 0 ? 1 : Math.min(1, (now - speakerEntered) / duration);
        double shift = LAYOUT.number("portraitEntranceX", 15) * (1 - entrance) * (1 - entrance);
        double initialAlpha = Math.clamp(LAYOUT.number("portraitEntranceAlpha", 0.65), 0, 1);

        gc.save();
        gc.setGlobalAlpha(initialAlpha + (1 - initialAlpha) * entrance);
        view.portrait(gc, portrait, LAYOUT.number("portraitWidthRatio", 0.86), LAYOUT.number("portraitHeightRatio", 0.84),
                LAYOUT.number("portraitCenterX", 400) + shift, LAYOUT.number("portraitBottom", 50));
        gc.restore();
    }

    private static void drawBox(GraphicsContext gc, GameViewport view) {
        if (PANEL == null && FRAME != null) {
            view.frame(gc, FRAME, LAYOUT.number("frameLeftCap", 125), LAYOUT.number("frameRightCap", 112),
                    LAYOUT.number("frameTopCap", 60), LAYOUT.number("frameBottomCap", 198));
            return;
        }

        double left = view.left() + LAYOUT.number("panelLeft", 40);
        double width = view.right() - LAYOUT.number("panelRight", 40) - left;
        double height = LAYOUT.number("panelHeight", 145);
        double y = view.bottom() - LAYOUT.number("panelBottomInset", 10) - height;
        if (PANEL != null) {
            gc.drawImage(PANEL, left, y, width, height);
        } else {
            gc.setFill(Color.rgb(17, 19, 28, 0.94));
            gc.fillRect(left, y, width, height);
        }
    }

    private static void drawSpeakerName(GraphicsContext gc, DialogueLine line, GameViewport view) {
        String speaker = line.getSpeaker();
        if (speaker == null || speaker.isBlank()) speaker = "???";

        gc.setFill(Color.GREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, LAYOUT.number("speakerFontSize", 20)));
        gc.fillText(speaker.strip(), view.left() + LAYOUT.number("speakerLeft", 63),
                view.bottom() - LAYOUT.number("speakerBottom", 128), LAYOUT.number("speakerWidth", 154));
    }

    private static Color getDialogueColor(DialogueType type) {
        return switch (type == null ? DialogueType.NORMAL : type) {
            case NORMAL, SPEECH, NARRATION -> Color.WHITE;
            case THOUGHTS, THOUGHT -> Color.DEEPSKYBLUE;
            case IMPORTANT -> Color.GOLD;
            case HELP -> Color.LIGHTGREEN;
        };
    }
}
