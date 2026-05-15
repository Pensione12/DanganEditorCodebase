package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.Dialogue.DialogueLine;
import org.example.Map.Characters.GameMapCharacter;
import org.example.States.DialogueType;
import org.example.States.NonstopdebateText;
import org.example.States.TrialState;
import org.example.Trial.NonStopDebate;
import org.example.Trial.NonStopDebateStatement;
import org.example.Trial.TrialManager;
import org.example.Trial.TruthBullet;
import org.example.World.GameWorld;
import java.util.Random;

import java.util.List;

/**
 * Renders all class trial UI:
 * - trial dialogue
 * - nonstop debate
 * DialogueHUDRenderer should only be used outside trial for different design.
 */
public class TrialHUDRenderer {

    private static Image trialHudImage =  new Image(
            "file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\trial_hud.png");
    private static Image trialBackgroundImage =
            new Image("file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\trial_background.jpg");;
    private static Image decoImage =
            new Image("file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\deco.png");
    private static Image cursorCrossImage = new Image(
            "file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\the cross.png");
    private static Image counterImage = new Image(
            "file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\counter.png");
    private static Image counterFace= new Image(
            "file:"+"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\GameAssets\\HUD\\counter_face.png");


    //TODO add custom dv3 break green scren for nsd
    private static String lastText = "";
    private static int visibleChars = 0;
    private static long lastTypeTime = 0;

    private static double debateTextX = 850;
    private static double debateTextTargetX = 180;
    private static double debateTextY = 220;

    private static double debateEnterSpeed = 0.22;
    private static double debateExitSpeed = 22;
    private static long debateHoldTime = 1_400_000_000L;

    private static String lastDebateText = "";
    private static long debateStateStartTime = 0;

    private static NonstopdebateText debateAnimState;

    private static double rotation = 0;
    private static double cursorRotation = 0;

    private static final long TYPE_DELAY = 30_000_000;

    private static double mouseX;
    private static double mouseY;

    private static final Random random = new Random();

    private static double currentStatementX = 0;
    private static double currentStatementY = 0;
    private static double currentStatementW = 0;
    private static double currentStatementH = 0;

    private static boolean showCounter = false;
    private static long counterStartTime = 0;

    public static void render(GraphicsContext gc, GameWorld world, int width, int height) {
        if (!world.getTrialManager().isActive()) {
            return;
        }

        drawTrialBackground(gc, width, height);
        drawDeco(gc);

        TrialManager trialManager = world.getTrialManager();

        if (trialManager.getCurrentState() == TrialState.DIALOGUE) {
            DialogueLine curLine = world.getDialogueManager().getCurrentLine();

            drawCurrentSpeakerSprite(gc, world, curLine);
            drawTrialHudImage(gc, width, height);
            drawTrialDialogue(gc, world, width, height);

        }

        if (trialManager.getCurrentState() == TrialState.NONSTOP_DEBATE) {
            drawNonstopDebate(gc, world, width, height);
        }

        drawCounterCutIn(gc);

    }

    public static void setMousePosition(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    private static void drawTrialHudImage(GraphicsContext gc, int width, int height) {
        gc.drawImage(trialHudImage, 0, 0, width, height);
    }

    private static void drawTrialBackground(GraphicsContext gc, int width, int height) {
        if (trialBackgroundImage != null) {
            gc.drawImage(trialBackgroundImage, 0, 0, width, height);
            return;
        }

        gc.setFill(Color.rgb(20, 20, 30));
        gc.fillRect(0, 0, width, height);
    }

    private static void drawTrialDialogue(GraphicsContext gc, GameWorld world, int width, int height) {
        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) {
            return;
        }

        String shownText = getTypedText(curLine.getText());

        DialogueLine shownLine = new DialogueLine(curLine.getSpeaker(), curLine.getEmotion(), shownText,
                curLine.getType());

        drawSpeakerName(gc, shownLine.getSpeaker());
        drawDialogueText(gc, shownLine.getText(), shownLine.getType());
        drawHelpText(gc);
    }

    private static void drawDeco(GraphicsContext gc) {
        rotation += 0.2;

        double x = -100;
        double y = 0;
        double w = 1000;
        double h = 1000;

        double centerX = x + w / 2;
        double centerY = y + h / 2;
        gc.save();
        gc.translate(centerX, centerY);
        gc.rotate(rotation);
        gc.drawImage(decoImage, -w / 2, -h / 2, w, h);
        gc.restore();
    }

    private static void drawCursor(GraphicsContext gc) {
        cursorRotation += 0.8;

        double offsetX = 17.5;
        double offsetY = -11;

        double crossW = 150;
        double crossH = 150;

        double centerX = mouseX + offsetX;
        double centerY = mouseY + offsetY;

        gc.save();
        gc.translate(centerX, centerY);
        gc.restore();

        gc.drawImage(cursorCrossImage, centerX - crossW / 2, centerY - crossH / 2, crossW, crossH);
    }

    private static void drawNonstopDebate(GraphicsContext gc, GameWorld world, int width, int height) {
        TrialManager trialManager = world.getTrialManager();
        NonStopDebate debate = trialManager.getActiveDebate();

        if (debate == null || debate.getCurrentStatement() == null) {
            return;
        }

        NonStopDebateStatement statement = debate.getCurrentStatement();

        drawDebateSpeakerSprite(gc, world, statement);

        updateDebateTextAnimation(trialManager, statement, width);

        String text = statement.getText();
        if (text == null) {
            text = "";
        }

        double fontSize = statement.isWeakPoint() ? 38 : 32;

        gc.setFill(statement.isWeakPoint() ? Color.GOLD : Color.WHITE);
        gc.setFont(Font.font("Arial",  FontWeight.EXTRA_BOLD, fontSize));

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(8);
        gc.strokeText(text, debateTextX, debateTextY);
        gc.fillText(text, debateTextX, debateTextY);

        currentStatementX = debateTextX;
        currentStatementY = debateTextY - fontSize;
        currentStatementW = text.length() * fontSize * 0.55;
        currentStatementH = fontSize + 10;

        drawTruthBullets(gc, trialManager);
        drawDebateHelpText(gc);
        drawCursor(gc);
    }

    public static boolean isCursorOnCurrentStatement() {
        double x = mouseX;
        double y = mouseY;

        return x >= currentStatementX
                && x <= currentStatementX + currentStatementW
                && y >= currentStatementY
                && y <= currentStatementY + currentStatementH;
    }

    private static void updateDebateTextAnimation(TrialManager trialManager, NonStopDebateStatement statement, int width) {
        String text = statement.getText();

        if (text == null) {
            text = "";
        }

        long now = System.nanoTime();

        if (!text.equals(lastDebateText)) {
            lastDebateText = text;

            debateTextX = width + random.nextDouble(120, 360);
            debateTextTargetX = random.nextDouble(50, 150);

            debateTextY = random.nextDouble(160, 290);

            debateEnterSpeed = random.nextDouble(0.16, 0.32);
            debateExitSpeed = random.nextDouble(18, 34);

            debateHoldTime = random.nextLong(1_000_000_000L, 2_000_000_000L);

            debateAnimState = NonstopdebateText.ENTER;
            debateStateStartTime = now;
        }

        if (debateAnimState == NonstopdebateText.ENTER) {
            debateTextX += (debateTextTargetX - debateTextX) * debateEnterSpeed;

            if (Math.abs(debateTextX - debateTextTargetX) < 3) {
                debateTextX = debateTextTargetX;
                debateAnimState = NonstopdebateText.HOLD;
                debateStateStartTime = now;
            }
            return;
        }

        if (debateAnimState == NonstopdebateText.HOLD) {
            if (now - debateStateStartTime >= debateHoldTime) {
                debateAnimState = NonstopdebateText.EXIT;
                debateStateStartTime = now;
            }
            return;
        }

        if (debateAnimState == NonstopdebateText.EXIT) {
            debateTextX -= debateExitSpeed;
            if (debateTextX < -900) {
                trialManager.nextDebateStatement();
            }
        }
    }

    private static String getTypedText(String fullText) {
        if (fullText == null) {
            fullText = "";
        }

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

        return fullText.substring(0, visibleChars);
    }

    private static void drawCounterSpeedLines(GraphicsContext gc) {
        if (counterImage == null) {
            return;
        }

        gc.drawImage(
                counterImage,
                20, 575, 980, 550,
                0, 0, 800, 600
        );
    }

    private static void drawCounterFace(GraphicsContext gc) {
        double x = 250;
        double y = -20;
        double w = 700;
        double h = 700;

        double centerX = x + w / 2;
        double centerY = y + h / 2;

        gc.save();
        gc.translate(centerX, centerY);
        gc.rotate(-8);
        gc.drawImage(counterFace, -w / 2, -h / 2, w, h);
        gc.restore();
    }

    private static void drawCounterText(GraphicsContext gc) {
        if (counterImage == null) {
            return;
        }

        //gc.drawImage(
          //      counterImage,
            //    35, 1170, 800, 520,
              //  70, 340, 650, 230
        //);

        gc.drawImage(
             counterImage,
            35, 1170, 800, 520,
          -200, 0, 700, 400
        );


    }

    private static void drawCounterCutIn(GraphicsContext gc) {
        if (!showCounter) {
            return;
        }

        long now = System.nanoTime();
        long duration = 900_000_000L;

        if (now - counterStartTime > duration) {
            showCounter = false;
            return;
        }

        drawCounterSpeedLines(gc);
        drawCounterText(gc);
        drawCounterFace(gc);

    }

    public static void showCounter() {
        showCounter = true;
        counterStartTime = System.nanoTime();
    }

    public static boolean isTyping() {
        return visibleChars < lastText.length();
    }

    public static void finishTyping() {
        visibleChars = lastText.length();
    }

    private static void drawSpeakerName(GraphicsContext gc, String speaker) {
        if (speaker == null || speaker.isBlank()) {
            speaker = "???";
        }

        String[] parts = speaker.split(" ", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";

        gc.setFill(Color.rgb(120, 255, 255));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        gc.fillText(firstName, 50, 400);
        gc.fillText(lastName, 50, 428);
    }

    private static void drawDialogueText(GraphicsContext gc, String text, DialogueType type) {
        if (text == null) {
            text = "";
        }

        gc.setFill(getDialogueColor(type));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        drawWrappedText(gc, text, 130, 515, 60, 26);
    }

    private static void drawHelpText(GraphicsContext gc) {
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        gc.fillText("ENTER -> SKIP/NEXT", 510, 567);
    }

    private static void drawDebateHelpText(GraphicsContext gc) {
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.fillText("ENTER -> NEXT STATEMENT", 450, 535);
        gc.fillText("TAB -> BULLET    SPACE -> SHOOT", 450, 560);
    }

    private static void drawTruthBullets(GraphicsContext gc, TrialManager trialManager) {
        List<TruthBullet> bullets = trialManager.getTruthBullets();
        TruthBullet selected = trialManager.getSelectedTruthBullet();

        if (bullets == null || bullets.isEmpty()) {
            gc.setFill(Color.RED);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            gc.fillText("No Truth Bullets", 90, 400);
            return;
        }

        int x = 90;
        int y = 390;

        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        for (TruthBullet bullet : bullets) {
            boolean selectedBullet = bullet == selected;

            if (selectedBullet) {
                gc.setFill(Color.GOLD);
            } else {
                gc.setFill(Color.rgb(40, 40, 40, 0.8));
            }

            gc.fillRoundRect(x, y, 160, 32, 10, 10);

            gc.setFill(Color.WHITE);
            gc.fillText(bullet.getTitle(), x + 10, y + 21);

            x += 170;
        }
    }

    private static void drawCurrentSpeakerSprite(GraphicsContext gc, GameWorld world, DialogueLine line) {
        if (line == null) {
            return;
        }

        GameMapCharacter character = world.getCharacterByName(line.getSpeaker());

        if (character == null) {
            return;
        }

        Image sprite = character.getSprite(line.getEmotion());

        if (sprite == null) {
            return;
        }

        gc.drawImage(sprite, 100, 70, 600, 500);
    }

    private static void drawDebateSpeakerSprite(GraphicsContext gc, GameWorld world, NonStopDebateStatement statement) {
        if (statement == null || statement.getSpeaker() == null) {
            return;
        }

        String speaker = statement.getSpeaker();
        GameMapCharacter character = world.getCharacterByName(speaker);
        Image sprite = character.getSprite(statement.getEmotion());

        if (sprite == null) {
            return;
        }

        gc.drawImage(sprite, 100, 70, 600, 500);
    }

    private static void drawWrappedText(GraphicsContext gc, String text, int x, int y, int maxWidth, int lineHeight) {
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

    private static Color getDialogueColor(DialogueType type) {
        return switch (type) {
            case NORMAL -> Color.WHITE;
            case THOUGHTS -> Color.DEEPSKYBLUE;
            case IMPORTANT -> Color.GOLD;
            case HELP -> Color.LIGHTGREEN;
        };
    }
}