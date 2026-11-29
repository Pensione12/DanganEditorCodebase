package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import org.example.UI.View.GameViewport;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueLine;
import org.example.Map.Characters.GameMapCharacter;
import org.example.States.DialogueType;
import org.example.World.GameWorld;
import org.example.utils.ImageLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Renders the normal dialogue HUD used outside class trials.
 * The renderer draws the dialogue box, speaker name, animated text,
 * speaker sprite, and text color based on the current dialogue line type.
 */
public class DialogueHUDRenderer {
    private static final Logger LOG = LoggerFactory.getLogger(DialogueHUDRenderer.class);

    private static final Image dialogueBoxImage = ImageLoader.load("/GameAssets/HUD/dialogue_hud.png");

    private static DialogueLine lastLine;
    private static long speakerEntered;



    /**
     * Renders the active dialogue line if dialogue is currently running.
     * If no dialogue is active or the current line is missing, nothing is drawn.
     * Otherwise the method updates the typewriter animation and renders the
     * dialogue HUD elements.
     *
     * @param gc graphics context used for drawing
     * @param world active game world containing dialogue and character data
     */
    public static void render(GraphicsContext gc, GameWorld world, GameViewport view) {
        if (!world.getDialogueManager().isActive()) {
            lastLine = null;
            return;
        }

        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) {
            return;
        }

        long now = System.nanoTime();
        if (curLine != lastLine) {
            if (lastLine == null || !java.util.Objects.equals(curLine.getSpeaker(), lastLine.getSpeaker())) {
                speakerEntered = now;
            }
            lastLine = curLine;
        }
        double entrance = Math.min(1, (now - speakerEntered) / 140_000_000.0);
        gc.save();
        gc.setGlobalAlpha(.65 + .35 * entrance);
        gc.translate(15 * (1 - entrance) * (1 - entrance), 0);
        drawCurrentSpeakerSprite(gc, world, curLine, view);
        gc.restore();
        view.frame(gc, dialogueBoxImage, 125, 112, 60, 198);
        if (curLine.getType() != DialogueType.NARRATION) drawSpeakerName(gc, curLine, view);
        gc.setFill(getDialogueColor(curLine.getType()));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        boolean complete = world.getDialogueManager().playback().draw(gc,
                view.left() + 100, view.bottom() - 109, view.width() - 212, 70, now);
        if (complete) {
            gc.save();
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.setFill(getDialogueColor(DialogueType.HELP));
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            gc.fillText("ENTER · F AUTO", view.right() - 112, view.bottom() - 24);
            gc.restore();
        }
    }

    private static void drawSpeakerName(GraphicsContext gc, DialogueLine curLine, GameViewport view) {
        String speaker = curLine.getSpeaker();

        if (speaker == null || speaker.isBlank()) {
            speaker = "???";
        }

        gc.setFill(Color.GREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        gc.fillText(speaker.strip(), view.left() + 63, view.bottom() - 128, 154);
    }

    private static void drawCurrentSpeakerSprite(GraphicsContext gc, GameWorld world, DialogueLine curLine, GameViewport view) {
        GameMapCharacter character = world.getCharacterByName(curLine.getSpeaker());

        if (character == null) {
            return;
        }

        Image sprite = character.getSprite(curLine.getEmotion());

        if (sprite == null) {
            LOG.warn("WARNING: Current sprite is null for: " + curLine.getSpeaker());
            return;
        }
        view.portrait(gc, sprite);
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
