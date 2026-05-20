package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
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

    private static String lastText = "";
    private static int visibleChars = 0;
    private static long lastTypeTime = 0;

    private static final long TYPE_DELAY = 30_000_000;


    /**
     * Renders the active dialogue line if dialogue is currently running.
     * If no dialogue is active or the current line is missing, nothing is drawn.
     * Otherwise the method updates the typewriter animation and renders the
     * dialogue HUD elements.
     *
     * @param gc graphics context used for drawing
     * @param world active game world containing dialogue and character data
     */
    public static void render(GraphicsContext gc, GameWorld world) {
        if (!world.getDialogueManager().isActive()) {
            return;
        }

        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) {
            return;
        }

        String fullText = curLine.getText();

        if (!fullText.equals(lastText)) {
            lastText = fullText;
            visibleChars = 0;
            lastTypeTime = System.nanoTime();
        }

        long now = System.nanoTime();

        if (now - lastTypeTime >= TYPE_DELAY && visibleChars < fullText.length()) {
            visibleChars++;
            lastTypeTime = now;
        }

        String shownText = fullText.substring(0, visibleChars);

        DialogueLine new_dialogue = new DialogueLine(curLine.getSpeaker(), curLine.getEmotion(), shownText, curLine.getType());

        drawCurrentSpeakerSprite(gc, world, new_dialogue);
        drawDialogueImage(gc);
        drawSpeakerName(gc, new_dialogue);
        drawDialogueText(gc, new_dialogue);
    }

    // use later to improve
    public static boolean isTyping() {
        return visibleChars < lastText.length();
    }

    // use later to improve
    public static void finishTyping() {
        visibleChars = lastText.length();
    }

    private static void drawDialogueImage(GraphicsContext gc) {
        double boxX = 20;
        double boxY = -100;
        double boxW = 760;
        double boxH = 700;

        gc.drawImage(dialogueBoxImage, boxX, boxY, boxW, boxH);

        gc.setFill(getDialogueColor(DialogueType.HELP));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        gc.fillText("Mouse1 -> SKIP/NEXT", 510, 567);
    }

    private static void drawSpeakerName(GraphicsContext gc, DialogueLine curLine) {
        String speaker = curLine.getSpeaker();

        if (speaker == null || speaker.isBlank()) {
            speaker = "???";
        }

        gc.setFill(Color.GREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        gc.fillText(speaker, 90, 458);
    }

    private static void drawtextinbounce(GraphicsContext gc, String text, int x, int y, int maxWidth, int lineHeight) {
        String[] words = text.split(" ");
        String line = "";
        int currentY = y;

        for (String word : words) {
            String testLine = line + word + " ";

            if(testLine.length() > maxWidth) {
                gc.fillText(line, x, currentY);
                line = word + " ";
                currentY += lineHeight;
            } else {
                line = testLine;
            }
        }

        if (!line.isEmpty()) {
            gc.fillText(line, x, currentY);
        }
    }

    private static void drawDialogueText(GraphicsContext gc, DialogueLine curLine) {
        String text = curLine.getText();

        if (text == null) {
            text = "";
        }

        gc.setFill(getDialogueColor(curLine.getType()));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        drawtextinbounce(gc, text, 130, 500, 60, 20);
    }

    private static void drawCurrentSpeakerSprite(GraphicsContext gc, GameWorld world, DialogueLine curLine) {
        GameMapCharacter character = world.getCharacterByName(curLine.getSpeaker());

        if (character == null) {
            return;
        }

        Image sprite = character.getSprite(curLine.getEmotion());

        if (sprite == null) {
            LOG.warn("WARNING: Current sprite is null for: " + curLine.getSpeaker());
            return;
        }
        double spriteX = 100;
        double spriteY = 70;
        double spriteW = 600;
        double spriteH = 500;

        gc.drawImage(sprite, spriteX, spriteY, spriteW, spriteH);
    }

    private static Color getDialogueColor(DialogueType type) {
        return switch (type) {
            case NORMAL -> Color.WHITE;
            case THOUGHTS -> Color.DEEPSKYBLUE;
            case IMPORTANT -> Color.GOLD;
            case HELP -> Color.LIGHTGREEN;
        };
    }
}
