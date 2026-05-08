package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.Dialogue.DialogueLine;
import org.example.World.GameWorld;

public class DialogueHUDRenderer {
    private static Image dialogueBoxImage;

    private static void loadImages() {
        if (dialogueBoxImage == null) {
            dialogueBoxImage = new Image("file:"+"resources\\GameAssets\\HUD\\dialogue_hud.png");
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

    private static void drawtextinbounce(GraphicsContext gc, String text, int x, int y, int maxWidth, int lineHeight) {
        String[] words = text.split(" ");
        String line = "";
        int currentY = y;

        for (String word : words) {
            String testLine = line + word + " ";

            if (testLine.length() * 13 > maxWidth) {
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

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        drawtextinbounce(gc, text, 130, 500, 570, 32);
    }
}