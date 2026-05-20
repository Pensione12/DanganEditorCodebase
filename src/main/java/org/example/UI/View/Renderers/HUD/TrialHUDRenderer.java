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
import org.example.Trial.Choice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

/**
 * Renders all class trial UI states.
 * This renderer handles trial dialogue
 * nonstop debate, truth bullets, choice
 * selection, cursor targeting, bullet shooting animation
 * correct hit effects,
 * HUD transitions,
 * and trial status elements such as health and timer.
 * All state used for animation is stored
 * statically because the renderer is
 * called every frame from {@link org.example.UI.View.GameView}
 */
public class TrialHUDRenderer {
    private static final Logger LOG = LoggerFactory.getLogger(TrialHUDRenderer.class);

    private static final Image trialHudImage = new Image("/GameAssets/HUD/trial_hud.png");
    private static final Image trialBackgroundImage = new Image("/GameAssets/HUD/trial_background.jpg");
    private static final Image decoImage = new Image("/GameAssets/HUD/deco.png");
    private static final Image cursorCrossImage = new Image("/GameAssets/HUD/the cross.png");
    private static final Image counterImage = new Image("/GameAssets/HUD/counter.png");
    private static final Image counterFace = new Image("/GameAssets/HUD/counter_face.png");
    private static final Image nonstopHudImage = new Image("/GameAssets/HUD/nonstopdebatehud.png");
    private static final Image breakImage = new Image("/GameAssets/HUD/break.png");
    private static final Image truthBullet = new Image("/GameAssets/HUD/bullet.png");

    //dialogue
    private static String lastText = "";
    private static int visibleChars = 0;
    private static long lastTypeTime = 0;

    private static final long TYPE_DELAY = 30_000_000;

    //flying text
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

    //cursor pos
    private static double mouseX;
    private static double mouseY;

    private static final Random random = new Random();

    //statement pos
    private static double currentStatementX = 0;
    private static double currentStatementY = 0;
    private static double currentStatementW = 0;
    private static double currentStatementH = 0;

    private static boolean correctHitActive = false;
    private static int correctHitFrame = 0;
    private static boolean correctHitFinished = false;

    //animation frame times
    private static final int FLASH_DURATION = 40;

    private static final int COUNTER_START = 80;
    private static final int COUNTER_DURATION = 100;

    private static final int SHAKE_START = 85;
    private static final int SHAKE_DURATION = 80;

    private static final int HUD_EXIT_START = 190;
    private static final int HUD_EXIT_DURATION = 250;
    private static final double HUD_EXIT_DISTANCE = 1000;

    private static final int CORRECT_HIT_TOTAL = HUD_EXIT_START + HUD_EXIT_DURATION;

    //shifting to right hud
    private static double hudExitOffsetX = 0;
    private static double hudExitAlpha = 1.0;
    private static boolean hideTrialSprite = false;

    //bullet mechanic
    private static boolean bulletShotActive = false;
    private static boolean bulletShotWasCorrect;
    private static int bulletShotFrame = 0;

    private static final int BULLET_FLY_DURATION = 30;
    private static final int BULLET_IMPACT_DURATION = 100;
    private static final int BULLET_TOTAL_DURATION = BULLET_FLY_DURATION + BULLET_IMPACT_DURATION;

    private static double bulletStartX;
    private static double bulletStartY;
    private static double bulletTargetX;
    private static double bulletTargetY;

    private static double bulletCurrentX;
    private static double bulletCurrentY;


    /**
     * Renders the current class trial screen.
     * The method checks the current trial state and renders based on correct mode:
     * dialogue
     * nonstop debate
     * choice selection.
     * If no trial is
     * active, nothing is drawn.
     *
     * @param gc graphics context used for drawing
     * @param world active game world containing trial and dialogue state
     * @param width current canvas width
     * @param height current canvas height
     */
    public static void render(GraphicsContext gc, GameWorld world, int width, int height) {
        if (!world.getTrialManager().isActive()) {
            return;
        }

        drawTrialBackground(gc);
        drawDeco(gc);

        TrialManager trialManager = world.getTrialManager();

        if (trialManager.getCurrentState() == TrialState.DIALOGUE) {
            renderDialogueMode(gc, world, width, height);
        }

        if (trialManager.getCurrentState() == TrialState.NONSTOP_DEBATE) {
            renderNonstopDebateMode(gc, world, width, height);
        }
        if (trialManager.getCurrentState() == TrialState.CHOICE) {
            renderChoiceMode(gc, world, width, height);
        }
    }

    private static void renderChoiceMode(GraphicsContext gc, GameWorld world, int width, int height) {
        if (world.getDialogueManager().isActive()) {
            renderDialogueMode(gc, world, width, height);
            return;
        }

        drawTrialStatusUI(gc, world.getTrialManager());
        drawChoiceBar(gc, world.getTrialManager(), width, height);
    }

    private static void renderDialogueMode(GraphicsContext gc, GameWorld world, int width, int height) {
        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        drawCurrentSpeakerSprite(gc, world, curLine);
        drawTrialHudImage(gc, width, height);
        drawTrialDialogue(gc, world);
    }

    private static void drawChoiceBar(GraphicsContext gc, TrialManager trialManager, int width, int height) {
        List<Choice> choices = trialManager.getCurrentChoices();

        if (choices == null || choices.isEmpty()) {
            return;
        }

        int selected = trialManager.getSelectedChoiceIndex();

        double boxW = 600;
        double optionH = 52;
        double gap = 12;

        double startX = (width - boxW) / 2.0;
        double startY = height - 270;

        String question = trialManager.getChoiceQuestion();

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));

        if (question != null && !question.isBlank()) {
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(5);
            gc.strokeText(question, startX, startY - 28);

            gc.setFill(Color.WHITE);
            gc.fillText(question, startX, startY - 28);
        }

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 22));

        for (int i = 0; i < choices.size(); i++) {
            double y = startY + i * (optionH + gap);

            boolean isSelected = i == selected;

            gc.setFill(isSelected
                    ? Color.rgb(190, 20, 55, 0.9)
                    : Color.rgb(0, 0, 0, 0.75));

            gc.fillRoundRect(startX, y, boxW, optionH, 16, 16);

            gc.setStroke(isSelected ? Color.WHITE : Color.GRAY);
            gc.setLineWidth(isSelected ? 4 : 2);
            gc.strokeRoundRect(startX, y, boxW, optionH, 16, 16);

            gc.setFill(Color.WHITE);

            if (isSelected) {
                gc.fillText("▶", startX + 20, y + 34);
            }

            gc.fillText(choices.get(i).getText(), startX + 65, y + 34);
        }
    }



    private static void renderNonstopDebateMode(GraphicsContext gc, GameWorld world, int width, int height) {
        updateCorrectHitSequence();
        updateBulletShot();

        TrialManager trialManager = world.getTrialManager();
        NonStopDebate debate = trialManager.getActiveDebate();

        double shakeX = getCorrectHitShakeX();

        gc.save();
        gc.translate(shakeX, 0);

        if (debate != null && debate.getCurrentStatement() != null && !hideTrialSprite) {
            drawDebateSpeakerSprite(gc, world, debate.getCurrentStatement());
        }

        gc.save();
        gc.translate(hudExitOffsetX, 0);
        gc.setGlobalAlpha(hudExitAlpha);

        drawNonstopDebate(gc, world);
        drawNonstopHudImage(gc, width, height);

        drawTruthBullets(gc, trialManager);

        gc.restore();

        drawBulletShot(gc);
        drawBulletImpact(gc);

        drawHudExitDarkOverlay(gc, width, height);
        drawBreakText(gc);
        drawCounterCutIn(gc);

        drawTrialStatusUI(gc, world.getTrialManager());
        gc.restore();
    }

    public static void startCorrectHitSequence() {
        correctHitActive = true;
        correctHitFinished = false;
        correctHitFrame = 0;

        hudExitOffsetX = 0;
        hudExitAlpha = 1.0;
        hideTrialSprite = false;
    }


    public static void startBulletShot(boolean correct) {

        if(bulletShotActive) {
            return;
        }

        bulletShotActive = true;
        bulletShotWasCorrect = correct;
        bulletShotFrame = 0;

        // target is cursor position
        bulletTargetX = mouseX;
        bulletTargetY = mouseY;

        bulletStartX = bulletTargetX + 350;
        bulletStartY = bulletTargetY - 100;

        bulletCurrentX = bulletStartX;
        bulletCurrentY = bulletStartY;
    }

    private static void updateBulletShot() {
        if (!bulletShotActive) {
            return;
        }

        if (bulletShotFrame < BULLET_FLY_DURATION) {
            double t = bulletShotFrame / (double) BULLET_FLY_DURATION;

            if (t > 1.0) {
                t = 1.0;
            }

            double eased = t * t;

            bulletCurrentX = bulletStartX + (bulletTargetX - bulletStartX) * eased;
            bulletCurrentY = bulletStartY + (bulletTargetY - bulletStartY) * eased;
        }

        bulletShotFrame++;

        if (bulletShotFrame >= BULLET_TOTAL_DURATION) {
            bulletShotActive = false;
            bulletShotFrame = 0;
        }
    }

    public static boolean isBulletShotActive() {
        return bulletShotActive;
    }

    public static boolean isCorrectHitActive() {
        return correctHitActive;
    }

    private static void updateCorrectHitSequence() {
        hudExitOffsetX = 0;
        hudExitAlpha = 1.0;
        hideTrialSprite = false;

        if (!correctHitActive) {
            return;
        }

        if (correctHitFrame >= HUD_EXIT_START) {
            int localFrame = correctHitFrame - HUD_EXIT_START;

            double progress = localFrame / (double) HUD_EXIT_DURATION;

            if (progress > 1.0) {
                progress = 1.0;
            }

            double eased = progress * progress * progress;

            hudExitOffsetX = eased * HUD_EXIT_DISTANCE;
            hudExitAlpha = 1.0 - progress * 0.35;
            hideTrialSprite = progress > 0.05;
        }

        correctHitFrame++;

        if (correctHitFrame >= CORRECT_HIT_TOTAL) {
            correctHitActive = false;
            correctHitFinished = true;

            correctHitFrame = 0;
            hudExitOffsetX = 0;
            hudExitAlpha = 1.0;
            hideTrialSprite = false;
        }
    }

    private static void drawBulletShot(GraphicsContext gc) {
        if (!bulletShotActive || bulletShotFrame >= BULLET_FLY_DURATION) {
            return;
        }

        double drawW = 120;
        double drawH = 55;

        gc.save();

        gc.translate(bulletCurrentX, bulletCurrentY);
        gc.drawImage(
                truthBullet,
                -drawW / 2.0,
                -drawH / 2.0,
                drawW,
                drawH
        );

        gc.restore();
    }

    private static void drawBulletImpact(GraphicsContext gc) {
        if (!bulletShotActive || !bulletShotWasCorrect) {
            return;
        }

        if (bulletShotFrame < BULLET_FLY_DURATION) {
            return;
        }

        int localFrame = bulletShotFrame - BULLET_FLY_DURATION;

        if (localFrame >= BULLET_IMPACT_DURATION) {
            return;
        }

        double progress = localFrame / (double) FLASH_DURATION;
        double alpha = 0.75 * (1.0 - progress);

        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
        gc.restore();
    }

    public static void resetCorrectHitFinished() {
        correctHitFinished = false;
    }

    public static boolean isCorrectHitFinished() {
        return correctHitFinished;
    }

    public static void setMousePosition(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    private static double getCorrectHitShakeX() {
        if (!correctHitActive) {
            return 0;
        }

        int localFrame = correctHitFrame - SHAKE_START;

        if (localFrame < 0 || localFrame >= SHAKE_DURATION) {
            return 0;
        }

        return switch (localFrame) {
            case 0, 1 -> 18;
            case 2, 3 -> -16;
            case 4, 5 -> 13;
            case 6, 7 -> -10;
            case 8, 9 -> 7;
            case 10, 11 -> -4;
            default -> 0;
        };
    }

    private static void drawTrialHudImage(GraphicsContext gc, int width, int height) {
        if(trialHudImage == null) {
            LOG.error("ERROR: Trial hud is null");
            return;
        }
        gc.drawImage(trialHudImage, 0, 0, width, height);
    }

    private static void drawNonstopHudImage(GraphicsContext gc, int width, int height) {
        if(nonstopHudImage == null) {
            LOG.error("ERROR: Nonstop hud is null");
            return;
        }
        gc.drawImage(nonstopHudImage, 0, 0, width, height);
    }

    private static void drawTrialBackground(GraphicsContext gc) {
        if(trialBackgroundImage == null) {
            LOG.error("ERROR: Trial backgorund image is null");
            return;
        }

        gc.drawImage(trialBackgroundImage, 0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }

    private static void drawDeco(GraphicsContext gc) {
        if(decoImage == null) {
            LOG.error("ERROR: Deco for trial is null");
            return;
        }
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

    private static void drawHudExitDarkOverlay(GraphicsContext gc, int width, int height) {
        if (!correctHitActive) {
            return;
        }

        if (correctHitFrame < HUD_EXIT_START) {
            return;
        }

        gc.save();
        gc.setGlobalAlpha(0.8);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, width, height);
        gc.restore();
    }

    private static void drawBreakText(GraphicsContext gc) {
        if(breakImage == null) {
            LOG.error("ERROR: Break image is null");
            return;
        }
        if (!correctHitActive) {
            return;
        }

        if (correctHitFrame < HUD_EXIT_START) {
            return;
        }

        int localFrame = correctHitFrame - HUD_EXIT_START;

        double progress = localFrame / (double) HUD_EXIT_DURATION;

        if (progress > 1.0) {
            progress = 1.0;
        }

        double alpha = Math.min(1.0, progress * 2.0);
        double scale = 0.75 + progress * 0.35;

        double destW = 560 * scale;
        double destH = 85 * scale;

        double destX = (gc.getCanvas().getWidth() - destW) / 2.0;
        double destY = 250 - (destH - 85) / 2.0;

        gc.save();
        gc.setGlobalAlpha(alpha * 0.85);

        gc.setGlobalAlpha(0.85 * alpha);
        gc.setFill(Color.rgb(0,0,0, 0.9));
        gc.fillRoundRect(
                destX - 80,
                destY - 60,
                destW + 160,
                destH + 120,
                24,
                24
        );

        gc.drawImage(
                breakImage,
                10, 2100, 950, 85,
                destX, destY, destW, destH
        );

        gc.restore();
    }



    private static void drawTrialDialogue(GraphicsContext gc, GameWorld world) {
        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) {
            return;
        }

        String shownText = getTypedText(curLine.getText());

        DialogueLine shownLine = new DialogueLine(
                curLine.getSpeaker(),
                curLine.getEmotion(),
                shownText,
                curLine.getType()
        );

        drawSpeakerName(gc, shownLine.getSpeaker());
        drawDialogueText(gc, shownLine.getText(), shownLine.getType());
        drawHelpText(gc);
    }

    private static void drawNonstopDebate(GraphicsContext gc, GameWorld world) {
        TrialManager trialManager = world.getTrialManager();
        NonStopDebate debate = trialManager.getActiveDebate();

        if (debate == null || debate.getCurrentStatement() == null) {
            return;
        }

        NonStopDebateStatement statement = debate.getCurrentStatement();

        updateDebateTextAnimation(trialManager, statement, gc.getCanvas().getWidth());

        String text = statement.getText();

        if (text == null) {
            text = "";
        }

        double fontSize = statement.isWeakPoint() ? 38 : 32;

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, fontSize));

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(8);
        gc.strokeText(text, debateTextX, debateTextY);

        gc.setFill(statement.isWeakPoint() ? Color.GOLD : Color.WHITE);
        gc.fillText(text, debateTextX, debateTextY);

        currentStatementX = debateTextX;
        currentStatementY = debateTextY - fontSize;
        currentStatementW = text.length() * fontSize * 0.55;
        currentStatementH = fontSize + 10;

        drawDebateHelpText(gc);
        drawCursor(gc);
    }

    private static void updateDebateTextAnimation(TrialManager trialManager,
                                                  NonStopDebateStatement statement,
                                                  double width) {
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

    public static boolean isCursorOnCurrentStatement() {
        double x = mouseX;
        double y = mouseY;

        return x >= currentStatementX
                && x <= currentStatementX + currentStatementW
                && y >= currentStatementY
                && y <= currentStatementY + currentStatementH;
    }

    private static void drawCursor(GraphicsContext gc) {
        if(cursorCrossImage == null) {
            LOG.error("ERROR: Cursor is null");
            return;
        }
        double offsetX = 17.5;
        double offsetY = -11;

        double crossW = 150;
        double crossH = 150;

        double centerX = mouseX + offsetX;
        double centerY = mouseY + offsetY;

        gc.drawImage(
                cursorCrossImage,
                centerX - crossW / 2,
                centerY - crossH / 2,
                crossW,
                crossH
        );
    }

    private static void drawCounterCutIn(GraphicsContext gc) {
        if (!correctHitActive) {
            return;
        }

        int localFrame = correctHitFrame - COUNTER_START;

        if (localFrame < 0 || localFrame > COUNTER_DURATION) {
            return;
        }

        drawCounterSpeedLines(gc);
        drawCounterText(gc);
        drawCounterFace(gc);
    }

    private static void drawCounterSpeedLines(GraphicsContext gc) {
        if(counterImage == null) {
            LOG.error("ERROR: counter image is null");
            return;
        }

        gc.drawImage(
                counterImage,
                520, 575, 460, 550,
                0, -100, 800, 700
        );
    }

    private static void drawCounterText(GraphicsContext gc) {
        if(counterImage == null) {
            LOG.error("ERROR: counter image is null");
            return;
        }

        gc.drawImage(
                counterImage,
                35, 1170, 800, 520,
                -200, 0, 700, 400
        );
    }

    private static void drawCounterFace(GraphicsContext gc) {
        if(counterFace == null) {
            LOG.error("ERROR: counter image is null");
            return;
        }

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
        TruthBullet selected = trialManager.getSelectedTruthBullet();

        if (selected == null) {
            return;
        }

        String title = selected.getTitle();

        double centerX = 280;
        double centerY = 520;

        gc.save();
        gc.translate(centerX, centerY);

        gc.rotate(-4);

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(6);
        gc.strokeText(title, -95, 8);

        gc.setFill(Color.WHITE);
        gc.fillText(title, -95, 8);

        gc.restore();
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
            LOG.info("ERROR: Sprite is null");
            return;
        }

        gc.drawImage(sprite, 100, 70, 600, 500);
    }

    private static void drawDebateSpeakerSprite(GraphicsContext gc,
                                                GameWorld world,
                                                NonStopDebateStatement statement) {
        if (statement == null || statement.getSpeaker() == null) {
            return;
        }

        String speaker = statement.getSpeaker();
        GameMapCharacter character = world.getCharacterByName(speaker);

        if (character == null) {
            return;
        }

        Image sprite = character.getSprite(statement.getEmotion());

        if (sprite == null) {
            LOG.error("ERROR: counter image is null");
            return;
        }

        gc.drawImage(sprite, 100, 70, 600, 500);
    }

    private static void drawWrappedText(GraphicsContext gc,
                                        String text,
                                        int x,
                                        int y,
                                        int maxWidth,
                                        int lineHeight) {
        String[] words = text.split(" ");
        String line = "";
        int currentY = y;

        for (String word : words) {
            String testLine = line + word + " ";

            if (testLine.length() > maxWidth) {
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

    private static void drawTrialStatusUI(GraphicsContext gc, TrialManager trialManager) {
        double x = 35;
        double y = 25;

        drawTimeUI(gc, trialManager, x, y);
        drawHealth(gc, trialManager);
    }

    private static void drawTimeUI(GraphicsContext gc, TrialManager trialManager, double x, double y) {
        int timeLeft = trialManager.getTimeLeft();
        int maxTime = trialManager.getMaxTime();

        double w = 230;
        double h = 36;

        double percent = maxTime <= 0 ? 0 : (double) timeLeft / maxTime;
        percent = Math.max(0, Math.min(1, percent));

        // shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillRoundRect(x + 4, y + 4, w, h, 12, 12);

        // outer box
        gc.setFill(Color.rgb(30, 30, 45, 0.90));
        gc.fillRoundRect(x, y, w, h, 12, 12);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, w, h, 12, 12);

        // label
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("TIME", x + 12, y + 24);

        // bar background
        double barX = x + 72;
        double barY = y + 9;
        double barW = 145;
        double barH = 18;

        gc.setFill(Color.rgb(10, 10, 15, 0.95));
        gc.fillRoundRect(barX, barY, barW, barH, 8, 8);

        // time bar
        if (percent > 0.5) {
            gc.setFill(Color.LIMEGREEN);
        } else if (percent > 0.25) {
            gc.setFill(Color.GOLD);
        } else {
            gc.setFill(Color.RED);
        }

        gc.fillRoundRect(barX, barY, barW * percent, barH, 8, 8);

        // number
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gc.fillText(String.valueOf(timeLeft), barX + 52, y + 24);
    }
    private static void drawHealth(GraphicsContext gc, TrialManager trialManager) {
        double percent = (double) trialManager.getHealth() / trialManager.getMaxHealth();
        percent = Math.max(0, Math.min(1, percent));

        double x = 493 + hudExitOffsetX;
        double y = 21;
        double w = 240;
        double h = 8;

        gc.save();
        gc.translate(x,y);

        gc.rotate(13);

        gc.setFill(Color.rgb(30, 30, 40, 0.9));
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.rgb(255, 0, 210));
        gc.fillRect(0, 0, w * percent, h);

        gc.fillRect(x, y, w * percent, 2);
        gc.restore();
    }
}

