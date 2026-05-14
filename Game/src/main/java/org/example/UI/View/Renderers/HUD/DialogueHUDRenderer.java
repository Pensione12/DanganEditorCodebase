package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.Dialogue.DialogueLine;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Characters.GameMapCharacter;
import org.example.States.DialogueType;
import org.example.World.GameWorld;

public class DialogueHUDRenderer {
    private static Image dialogueBoxImage;
    private static Image trialBoxImage;

    private static Image hud;

    private static String lastText = "";
    private static int visibleChars = 0;
    private static long lastTypeTime = 0;

    private static final long TYPE_DELAY = 30_000_000;

    private static void loadImages() {
        if (dialogueBoxImage == null) {
            dialogueBoxImage = new Image("file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\dialogue_hud.png");
        }

        if(trialBoxImage == null) {
            trialBoxImage = new Image("file:"+"C:\\Users\\valor\\Downloads\\new_danganronpa_v3__killing_harmony_class_trial_ui_by_drizzlemonster2567_dfla7o8.png");
        }
    }

    public static void render(GraphicsContext gc, GameWorld world, int width, int height) {
        if (!world.getDialogueManager().isActive()) {
            return;
        }

        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) {
            return;
        }

        if (world.getTrialManager().isActive()) {
            hud = trialBoxImage;
        } else {
            hud = dialogueBoxImage;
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

        loadImages();

        drawCurrentSpeakerSprite(gc, world, new_dialogue);
        drawDialogueImage(gc, width, height);
        drawSpeakerName(gc, new_dialogue, width, height);
        drawDialogueText(gc, new_dialogue, width, height);
    }

    public static boolean isTyping() {
        return visibleChars < lastText.length();
    }

    public static void finishTyping() {
        visibleChars = lastText.length();
    }

    private static void drawDialogueImage(GraphicsContext gc, int windowWidth, int windowHeight) {
        double boxX = 20;
        double boxY = -100;
        double boxW = 760;
        double boxH = 700;

        System.out.println(hud);
        gc.drawImage(hud, boxX, boxY, boxW, boxH);

        gc.setFill(getDialogueColor(DialogueType.HELP));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        gc.fillText("Mouse1 -> SKIP/NEXT", 510, 567);
    }

    private static void drawSpeakerName(GraphicsContext gc, DialogueLine curLine, int windowWidth, int windowHeight) {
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
                System.out.println("Im bigger");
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

    private static void drawDialogueText(GraphicsContext gc, DialogueLine curLine, int windowWidth, int windowHeight) {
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
            System.out.println("Current sprite is null for: " + curLine.getSpeaker());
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