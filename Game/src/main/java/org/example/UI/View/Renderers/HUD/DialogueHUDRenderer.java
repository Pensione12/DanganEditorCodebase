package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.Dialogue.DialogueLine;
import org.example.Map.Characters.GameMapCharacter;
import org.example.World.GameWorld;

public class DialogueHUDRenderer {
    private static Image dialogueBoxImage;

    private static void loadImages() {
        if (dialogueBoxImage == null) {
            dialogueBoxImage = new Image("file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\dialogue_hud.png");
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

        loadImages();

        drawCurrentSpeakerSprite(gc, world, curLine);

        drawDialogueImage(gc, width, height);
        drawSpeakerName(gc, curLine, width, height);
        drawDialogueText(gc, curLine, width, height);
    }

    private static void drawDialogueImage(GraphicsContext gc, int windowWidth, int windowHeight) {
        double boxX = 20;
        double boxY = -100;
        double boxW = 760;
        double boxH = 700;

        gc.drawImage(dialogueBoxImage, boxX, boxY, boxW, boxH);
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


    //nefunguje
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
            System.out.println("not empty");
            gc.fillText(line, x, currentY);
        }
    }

    private static void drawDialogueText(GraphicsContext gc, DialogueLine curLine, int windowWidth, int windowHeight) {
        String text = curLine.getText();

        if (text == null) {
            text = "";
        }

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        drawtextinbounce(gc, text, 130, 500, 570, 5);
    }

    private static void drawCurrentSpeakerSprite(GraphicsContext gc, GameWorld world, DialogueLine curLine) {
        GameMapCharacter character = world.getCharacterByName(curLine.getSpeaker());

        if (character == null) {
            System.out.println("Dialogue character not found: " + curLine.getSpeaker());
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
}