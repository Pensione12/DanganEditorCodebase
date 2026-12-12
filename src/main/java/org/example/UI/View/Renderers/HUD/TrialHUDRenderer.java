package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Point2D;
import org.example.UI.View.GameViewport;
import org.example.UI.View.Renderers.HUD.Records.DebateMotionSample;
import org.example.UI.View.Renderers.HUD.Records.DebatePose;
import org.example.UI.View.Renderers.BackgroundRenderer;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueLine;
import org.example.States.DialogueType;
import org.example.States.TrialState;
import org.example.Trial.NonStopDebate;
import org.example.Trial.NonStopDebateStatement;
import org.example.Trial.TrialManager;
import org.example.Trial.TruthBullet;
import org.example.World.GameWorld;
import org.example.Trial.Choice;
import org.example.utils.PortraitLoader;

import java.util.List;
import java.util.Objects;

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

    private static final HudLayout TRIAL = HudLayout.section("trial");
    private static final HudLayout DEBATE = HudLayout.section("debate");
    private static final HudLayout EFFECTS = HudLayout.section("trialEffects");

    private static final Image trialFrame = TRIAL.image("dialogueFrameImage", "/GameAssets/HUD/trial_hud.png");
    private static final Image dialoguePanel = TRIAL.image("dialoguePanelImage", null);
    private static final Image trialBackground = TRIAL.image("backgroundImage", "/GameAssets/HUD/trial_background.jpg");
    private static final Image decoration = TRIAL.image("decorationImage", "/GameAssets/HUD/deco.png");
    private static final Image debateFrame = DEBATE.image("frameImage", "/GameAssets/HUD/nonstopdebatehud.png");
    private static final Image cursor = DEBATE.image("cursorImage", "/GameAssets/HUD/the cross.png");
    private static final Image counterPortrait = EFFECTS.image("counterPortraitImage", "/GameAssets/HUD/counter_face.png");
    private static final Image counterBackground = EFFECTS.image("counterBackgroundImage", "/GameAssets/HUD/counter.png");
    private static final Image counterWord = EFFECTS.image("counterWordImage", "/GameAssets/HUD/counter.png");
    private static final Image breakImage = EFFECTS.image("breakImage", "/GameAssets/HUD/break.png");

    private static final long MILLIS = 1_000_000L;
    private static final long BULLET_FLIGHT = TruthBulletEffects.TRAVEL_MILLIS * MILLIS;
    private static final long REJECTED_DURATION = 680 * MILLIS;
    private static final long CONFIRM_DURATION = 440L * 1_000_000_000L / 60;

    private static final Color REJECTED_COLOR = Color.web("#ff789c");

    private static DialogueLine lastDialogueLine;
    private static long dialogueStartedAt;
    private enum Overlay { FILE, FAILURE }
    private static Object previousScreen;
    private static long screenChangedAt;
    private static NonStopDebateStatement lastStatement;
    private static NonStopDebate currentDebate;
    private static int statementSeed;
    private static DebateMotion.Entrance entrance = DebateMotion.Entrance.SNAP;
    private static DebatePose statementPose = new DebatePose(0, 0, 0);
    private static DebatePose interruptedPose;
    private static boolean speakerChanged;
    private static NonStopDebateStatement interrupted;
    private static double interruptedX, interruptedY, interruptedMaxWidth, lastBaseline, lastMaxWidth;
    private static double mouseX = Double.NaN;
    private static double mouseY = Double.NaN;
    private static double targetLeft, targetRight;
    private static double currentStatementX;
    private static double currentStatementY;
    private static double currentStatementW;
    private static double visibleTextWidth;
    private static double outgoingLeft, outgoingRight, outgoingTop, outgoingBottom;
    private static DebatePose outgoingPose;
    private static double currentStatementH;

    private static Runnable onCounterShown;
    private static boolean correctHitActive;
    private static boolean correctHitFinished;
    private static long correctHitStartedAt;

    private static boolean bulletShotActive;
    private static boolean bulletShotWasCorrect;
    private static boolean bulletHitStatement;
    private static NonStopDebateStatement struckStatement;
    private static long bulletShotStartedAt;
    private static double bulletTargetX;
    private static double bulletTargetY;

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
     * @param view visible game area in logical coordinates
     */
    public static void render(GraphicsContext gc, GameWorld world, GameViewport view) {
        if (!world.getTrialManager().isActive()) {
            return;
        }

        visibleTextWidth = 0;
        outgoingLeft = outgoingRight = 0;
        long now = System.nanoTime();
        if (!BackgroundRenderer.drawDialogue(gc, view, world.getDialogueManager().getBackground())
                && trialBackground != null) view.cover(gc, trialBackground);
        drawDeco(gc, now);

        TrialManager trialManager = world.getTrialManager();
        boolean failed = trialManager.hasFailed();
        Object screen = failed ? Overlay.FAILURE : trialManager.isCaseFileOpen() ? Overlay.FILE : trialManager.getCurrentStep();
        if (screen != previousScreen) {
            previousScreen = screen;
            screenChangedAt = now;
        }
        if (failed || currentDebate != trialManager.getActiveDebate()) {
            currentDebate = trialManager.getActiveDebate();
            lastStatement = null;
            bulletShotActive = correctHitActive = correctHitFinished = false;
            onCounterShown = null;
            currentStatementW = 0;
        }
        if (failed) {
            lastDialogueLine = null;
            drawFailure(gc, view, trialManager);
        } else if (trialManager.isCaseFileOpen()) {
            currentStatementW = 0;
            CaseFileRenderer.render(gc, view, trialManager);
        } else if (trialManager.getCurrentState() == TrialState.CLOSING_ARGUMENT) {
            ClosingArgumentRenderer.render(gc, view, trialManager, now);
        } else switch (trialManager.getCurrentState()) {
            case DIALOGUE -> renderDialogueMode(gc, world, view, now);
            case NONSTOP_DEBATE -> renderNonstopDebateMode(gc, world, view, now);
            case REBUTTAL -> {
                SlashRebuttalRenderer.render(gc, world, view, now);
                drawTrialStatusUI(gc, trialManager, view);
            }
            case CHOICE -> renderChoiceMode(gc, world, view, now);
            case null, default -> { }
        }
        drawScreenTransition(gc, view, now - screenChangedAt);
    }

    private static void drawScreenTransition(GraphicsContext gc, GameViewport view, long age) {
        if (age >= 185 * MILLIS) return;
        double remaining = 1 - progress(age, 185 * MILLIS);
        double edge = view.left() - 95 + (view.width() + 95) * remaining * remaining;
        double[] ys = {view.top(), view.top(), view.bottom(), view.bottom()};
        gc.setFill(Color.web("#ffca43"));
        gc.fillPolygon(new double[]{view.left(), edge + 90, edge + 7, view.left()}, ys, 4);
        gc.setFill(Color.web("#17131c"));
        gc.fillPolygon(new double[]{view.left(), edge + 83, edge, view.left()}, ys, 4);
    }

    private static void drawFailure(GraphicsContext gc, GameViewport view, TrialManager trial) {
        double center = GameViewport.BASE_WIDTH / 2.0;
        double width = TRIAL.number("failureWidth", 610);
        double left = center - width / 2;
        double height = TRIAL.number("failureHeight", 212);
        double top = GameViewport.BASE_HEIGHT / 2.0 - height / 2;
        String verdict = trial.getHealth() <= 0 ? "Insufficient evidence" : "Time expired";

        gc.save();
        gc.setFill(Color.rgb(9, 6, 14, .73));
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        gc.setFill(Color.rgb(29, 19, 39, .97));
        gc.fillRoundRect(left, top, width, height, 22, 22);
        gc.setStroke(REJECTED_COLOR);
        gc.setLineWidth(2);
        gc.strokeRoundRect(left, top, width, height, 22, 22);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(REJECTED_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 16));
        gc.fillText("TRIAL SUSPENDED", center, top + height * 52 / 212);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 40));
        gc.fillText(verdict, center, top + height * 109 / 212);
        gc.setStroke(Color.rgb(255, 120, 156, .35));
        gc.strokeLine(left + 37, top + height * 140 / 212, left + width - 37, top + height * 140 / 212);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("ENTER  Retry trial", center - width * 127 / 610, top + height * 178 / 212);
        gc.fillText("ESC  Return to map", center + width * 127 / 610, top + height * 178 / 212);
        gc.restore();
    }

    private static void renderChoiceMode(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        if (world.getDialogueManager().isActive()) {
            renderDialogueMode(gc, world, view, now);
            return;
        }

        drawTrialStatusUI(gc, world.getTrialManager(), view);
        drawChoiceBar(gc, world.getTrialManager(), view);
    }

    private static void renderDialogueMode(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        DialogueLine curLine = world.getDialogueManager().getCurrentLine();

        if (curLine == null) return;
        if (lastDialogueLine == null || !java.util.Objects.equals(lastDialogueLine.getSpeaker(), curLine.getSpeaker())) {
            dialogueStartedAt = now;
        }
        lastDialogueLine = curLine;
        double accent = 1 - progress(now - dialogueStartedAt, 180 * MILLIS);
        gc.save();
        gc.translate(28 * accent * accent, 0);
        gc.setGlobalAlpha(1 - .25 * accent);
        drawPortrait(gc, view, curLine.getSpeaker(), curLine.getPoseId());
        gc.restore();
        drawTrialHudImage(gc, view);
        if (curLine.getType() != DialogueType.NARRATION) drawSpeakerName(gc, curLine.getSpeaker(), view);
        gc.setFill(getDialogueColor(curLine.getType()));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, TRIAL.number("dialogueFontSize", 22)));
        double left = TRIAL.number("dialogueTextLeft", 116);
        double right = TRIAL.number("dialogueTextRight", 149);
        var dialogue = world.getDialogueManager();
        boolean complete = dialogue.playback().draw(gc,
                view.left() + left, view.bottom() - TRIAL.number("dialogueTextBottom", 109),
                view.width() - left - right, TRIAL.number("dialogueTextHeight", 76), now);
        if (dialogue.pendingChoice() != null) {
            DialogueChoiceRenderer.render(gc, view, dialogue);
        } else if (complete) {
            drawHelpText(gc, view);
        }
    }

    private static void drawChoiceBar(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        List<Choice> choices = trialManager.getCurrentChoices();

        if (choices == null || choices.isEmpty()) {
            return;
        }

        int selected = trialManager.getSelectedChoiceIndex();

        double boxW = Math.min(TRIAL.number("choiceMaxWidth", 820), view.width() - 2 * TRIAL.number("choiceSideMargin", 75));
        double optionH = TRIAL.number("choiceRowHeight", 52);
        double gap = TRIAL.number("choiceRowGap", 12);

        double startX = (GameViewport.BASE_WIDTH - boxW) / 2.0;
        double startY = view.bottom() - TRIAL.number("choiceBottom", 270);
        double optionBaseline = optionH * 34 / 52;
        double textInset = TRIAL.number("choiceTextInset", 65);

        String question = trialManager.getChoiceQuestion();

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));

        if (question != null && !question.isBlank()) {
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(5);
            gc.strokeText(question, startX, startY - TRIAL.number("choiceQuestionGap", 28), boxW);

            gc.setFill(Color.WHITE);
            gc.fillText(question, startX, startY - TRIAL.number("choiceQuestionGap", 28), boxW);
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
                gc.fillText("▶", startX + TRIAL.number("choiceMarkerInset", 20), y + optionBaseline);
            }

            gc.fillText(choices.get(i).getText(), startX + textInset, y + optionBaseline, boxW - textInset - TRIAL.number("choiceTextRightInset", 30));
        }
    }

    private static void renderNonstopDebateMode(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        long shotAge = now - bulletShotStartedAt;
        long impactAge = shotAge - BULLET_FLIGHT;
        long confirmAge = now - correctHitStartedAt;
        double frame = correctHitActive ? confirmAge * 60.0 / 1_000_000_000 : 0;
        double exit = Math.clamp((frame - 190) / 250, 0, 1);
        long shotDuration = bulletShotWasCorrect ? CONFIRM_DURATION : BULLET_FLIGHT + REJECTED_DURATION;
        if (bulletShotActive && shotAge >= shotDuration) bulletShotActive = false;

        TrialManager trial = world.getTrialManager();
        NonStopDebate debate = trial.getActiveDebate();
        if (debate != null && debate.getCurrentStatement() != null && debate.getCurrentStatement() != lastStatement) {
            beginDebateStatement(debate.getCurrentStatement());
        }
        double kick = 0;
        if (bulletShotActive && impactAge >= 0 && impactAge < 170 * MILLIS) {
            double t = progress(impactAge, 170 * MILLIS);
            kick = (bulletShotWasCorrect ? 12 : bulletHitStatement ? 5 : 0) * Math.cos(t * 15) * (1 - t) * (1 - t);
        }
        double counterShake = 0;
        if (frame >= 85 && frame < 97) {
            double[] offsets = {18, -16, 13, -10, 7, -4};
            counterShake = offsets[(int) ((frame - 85) / 2)];
        }

        gc.save();
        gc.translate(counterShake - kick, -kick * .12);
        if (debate != null && debate.getCurrentStatement() != null && exit <= .05) {
            gc.save();
            double accent = !correctHitActive && speakerChanged
                    ? 1 - progress(debate.getStatementAge(), debate.timing().entry()) : 0;
            gc.translate(16 * accent * accent, 0);
            gc.setGlobalAlpha(1 - .18 * accent);
            var statement = debate.getCurrentStatement();
            drawPortrait(gc, view, statement.getSpeaker(), statement.getPoseId());
            gc.restore();
        }
        gc.save();
        gc.translate(exit * exit * exit * (view.width() + 200), 0);
        gc.setGlobalAlpha(1 - .35 * exit);
        drawNonstopDebate(gc, world, view, now);
        drawNonstopHudImage(gc, view);
        drawTruthBullets(gc, trial, view);
        drawTrialStatusUI(gc, trial, view);
        if (!correctHitActive) drawDebateControls(gc, view);
        gc.restore();
        if (!correctHitActive) drawCursor(gc);
        if (bulletShotActive) {
            if (shotAge < BULLET_FLIGHT) {
                TruthBulletEffects.flight(gc, view, bulletTargetX, bulletTargetY, progress(shotAge, BULLET_FLIGHT));
            } else {
                TruthBulletEffects.impact(gc, view, bulletTargetX, bulletTargetY, impactAge / (double) MILLIS,
                        bulletShotWasCorrect, bulletHitStatement);
                if (!bulletShotWasCorrect) drawShotFeedback(gc, view, impactAge);
            }
        }
        if (frame >= 80 && frame <= 180) {
            drawCounterCutIn(gc, view);
            if (onCounterShown != null) {
                Runnable cue = onCounterShown;
                onCounterShown = null;
                cue.run();
            }
        }
        if (frame >= 190) drawBreak(gc, view, exit);
        gc.restore();

        if (correctHitActive && confirmAge >= CONFIRM_DURATION) {
            correctHitActive = false;
            onCounterShown = null;
            correctHitFinished = true;
        }
    }

    public static void startCorrectHitSequence() {
        startCorrectHitSequence(null);
    }

    public static void startCorrectHitSequence(Runnable counterCue) {
        onCounterShown = counterCue;
        correctHitActive = true;
        correctHitFinished = false;
        correctHitStartedAt = System.nanoTime();
    }

    public static void startBulletShot(boolean correct, boolean hitStatement) {
        if (bulletShotActive || !hasAimPosition()) {
            return;
        }
        bulletShotActive = true;
        bulletShotWasCorrect = correct;
        bulletHitStatement = hitStatement;
        struckStatement = hitStatement && (isCursorOnCurrentStatement(lastStatement) || cursorOnVisibleText())
                ? lastStatement : null;
        bulletShotStartedAt = System.nanoTime();
        bulletTargetX = mouseX;
        bulletTargetY = mouseY;
    }

    public static boolean isBulletShotActive() {
        return bulletShotActive;
    }

    public static boolean isCorrectHitActive() {
        return correctHitActive;
    }

    /** The original COUNTER composition, using its two atlas regions and separate portrait. */
    private static void drawCounterCutIn(GraphicsContext gc, GameViewport view) {
        gc.save();
        double bleed = EFFECTS.number("counterBackgroundBleed", 20);
        double top = view.height() * EFFECTS.number("counterBackgroundTopRatio", 0.16666666666666666);
        drawCutInImage(gc, counterBackground, "counterBackground",
                view.left() - bleed, view.top() - top, view.width() + 2 * bleed, view.height() + top);

        double wordWidth = Math.min(view.width() * EFFECTS.number("counterWordWidthRatio", 0.65),
                view.height() * EFFECTS.number("counterWordMaxHeightRatio", 1.04));
        double wordHeight = wordWidth * EFFECTS.number("counterWordAspectHeight", 590.0 / 790);
        double wordX = view.left() + EFFECTS.number("counterWordLeft", 10);
        double wordY = EFFECTS.number("counterWordCenterY", 288);
        if (counterWord != null) {
            drawCutInImage(gc, counterWord, "counterWord", wordX, wordY - wordHeight / 2, wordWidth, wordHeight);
        } else {
            gc.setFill(Color.GOLD);
            gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 64));
            gc.fillText("COUNTER", wordX, wordY, wordWidth);
        }

        if (counterPortrait != null) {
            double faceSize = Math.min(view.height() * EFFECTS.number("counterPortraitHeightRatio", 1.17),
                    view.width() * EFFECTS.number("counterPortraitWidthRatio", 0.91));
            gc.save();
            gc.translate(view.right() - faceSize * EFFECTS.number("counterPortraitRightRatio", 0.29), EFFECTS.number("counterPortraitCenterY", 330));
            gc.rotate(EFFECTS.number("counterPortraitAngle", -8));
            gc.drawImage(counterPortrait, -faceSize / 2, -faceSize / 2, faceSize, faceSize);
            gc.restore();
        }
        gc.restore();
    }

    private static void drawBreak(GraphicsContext gc, GameViewport view, double exit) {
        gc.save();
        gc.setFill(Color.rgb(0, 0, 0, .80));
        gc.fillRect(view.left() - 20, view.top(), view.width() + 40, view.height());
        double size = .75 + exit * .35;
        double w = EFFECTS.number("breakWidth", 560) * size, h = EFFECTS.number("breakHeight", 85) * size;
        double x = EFFECTS.number("breakCenterX", 400) - w / 2, y = EFFECTS.number("breakCenterY", 292.5) - h / 2;
        gc.setGlobalAlpha(.85 * Math.min(1, exit * 2));
        gc.setFill(Color.rgb(0, 0, 0, .9));
        gc.fillRoundRect(x - 80, y - 60, w + 160, h + 120, 24, 24);
        if (breakImage != null) {
            drawCutInImage(gc, breakImage, "break", x, y, w, h);
        } else {
            gc.setFill(Color.WHITE);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, h * .7));
            gc.fillText("BREAK", x + w / 2, y + h * .75);
        }
        gc.restore();
    }

    private static void drawCutInImage(GraphicsContext gc, Image image, String layer,
                                       double x, double y, double width, double height) {
        if (image == null) return;

        var source = switch (layer) {
            case "counterBackground" -> new Rectangle2D(521, 578, 459, 547);
            case "counterWord" -> new Rectangle2D(21, 1151, 790, 590);
            default -> new Rectangle2D(10, 2100, 950, 85);
        };
        double sx = EFFECTS.number(layer + "SourceX", source.getMinX());
        double sy = EFFECTS.number(layer + "SourceY", source.getMinY());
        double sw = EFFECTS.number(layer + "SourceWidth", source.getWidth());
        double sh = EFFECTS.number(layer + "SourceHeight", source.getHeight());
        if (sx >= 0 && sy >= 0 && sw > 0 && sh > 0 && sx + sw <= image.getWidth() && sy + sh <= image.getHeight()) {
            gc.drawImage(image, sx, sy, sw, sh, x, y, width, height);
        } else {
            gc.drawImage(image, x, y, width, height);
        }
    }

    private static void drawShotFeedback(GraphicsContext gc, GameViewport view, long impactAge) {
        double appear = progress(impactAge, 100 * MILLIS);
        double exit = progress(impactAge - (REJECTED_DURATION - 150 * MILLIS), 150 * MILLIS);
        double width = DEBATE.number("feedbackWidth", 350);
        double x = (GameViewport.BASE_WIDTH - width) / 2;
        double y = view.bottom() - DEBATE.number("feedbackBottom", 205) + (1 - appear) * 12;
        String label = bulletHitStatement ? "EVIDENCE REJECTED  ·  −1 LIFE" : "MISSED  ·  −1 LIFE";

        gc.save();
        gc.setGlobalAlpha(appear * (1 - exit));
        gc.setFill(Color.rgb(20, 14, 29, .94));
        gc.fillRoundRect(x, y, width, 48, 12, 12);
        gc.setFill(REJECTED_COLOR);
        gc.fillRoundRect(x + 3, y + 5, 5, 38, 3, 3);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 20));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(label, GameViewport.BASE_WIDTH / 2.0, y + 33);
        gc.restore();
    }

    private static void drawDebateControls(GraphicsContext gc, GameViewport view) {
        double x = view.right() - DEBATE.number("controlsRight", 355);
        double y = view.bottom() - DEBATE.number("controlsBottom", 76);
        double width = DEBATE.number("controlsWidth", 328);
        double height = DEBATE.number("controlsHeight", 35);
        gc.setFill(Color.rgb(16, 14, 24, .92));
        gc.fillRoundRect(x, y, width, height, 8, 8);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.fillText("E  Case file     TAB  Evidence     SPACE  Fire", x + 13, y + height * 23 / 35, width - 26);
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

    private static double progress(long elapsed, long duration) {
        return Math.max(0, Math.min(1, elapsed / (double) duration));
    }

    private static void drawTrialHudImage(GraphicsContext gc, GameViewport view) {
        if (dialoguePanel == null && trialFrame != null) {
            view.frame(gc, trialFrame, TRIAL.number("dialogueFrameLeftCap", 172), TRIAL.number("dialogueFrameRightCap", 132),
                    TRIAL.number("dialogueFrameTopCap", 110), TRIAL.number("dialogueFrameBottomCap", 138));
            return;
        }

        double x = view.left() + TRIAL.number("dialoguePanelLeft", 96);
        double width = view.right() - x - TRIAL.number("dialoguePanelRight", 125);
        double height = TRIAL.number("dialoguePanelHeight", 114);
        double y = view.bottom() - TRIAL.number("dialoguePanelBottomInset", 22) - height;
        if (dialoguePanel != null) {
            gc.drawImage(dialoguePanel, x, y, width, height);
        } else {
            gc.setFill(Color.rgb(20, 17, 29, .94));
            gc.fillRoundRect(x, y, width, height, 12, 12);
            gc.setStroke(Color.rgb(118, 213, 230, .7));
            gc.strokeRoundRect(x, y, width, height, 12, 12);
        }
    }

    private static void drawNonstopHudImage(GraphicsContext gc, GameViewport view) {
        view.frame(gc, debateFrame, DEBATE.number("frameLeftCap", 472), DEBATE.number("frameRightCap", 315),
                DEBATE.number("frameTopCap", 102), DEBATE.number("frameBottomCap", 164));
    }

    private static void drawDeco(GraphicsContext gc, long now) {
        if (decoration == null) return;

        double size = TRIAL.number("decorationSize", 1000);
        gc.save();
        gc.translate(TRIAL.number("decorationCenterX", 400), TRIAL.number("decorationCenterY", 500));
        gc.rotate((now % (30_000 * MILLIS)) * 360 / (30_000.0 * MILLIS));
        gc.drawImage(decoration, -size / 2, -size / 2, size, size);
        gc.restore();
    }

    private static void beginDebateStatement(NonStopDebateStatement statement) {
        speakerChanged = lastStatement == null || !Objects.equals(lastStatement.getSpeaker(), statement.getSpeaker());
        interrupted = statement.interrupts() && statement != lastStatement ? lastStatement : null;
        interruptedX = currentStatementX;
        interruptedY = lastBaseline;
        interruptedMaxWidth = lastMaxWidth;
        interruptedPose = statementPose;
        lastStatement = statement;
        String text = Objects.toString(statement.getText(), "");
        statementSeed = Objects.hash(statement.getSpeaker(), text);
        entrance = DebateMotion.choose(statement);
    }

    private static void drawNonstopDebate(GraphicsContext gc, GameWorld world, GameViewport view, long now) {
        TrialManager trial = world.getTrialManager();
        NonStopDebate debate = trial.getActiveDebate();
        if (debate == null || debate.getCurrentStatement() == null) {
            currentStatementW = 0;
            return;
        }

        NonStopDebateStatement statement = debate.getCurrentStatement();
        String text = statement.getText() == null ? "" : statement.getText();

        double weakPointFont = DEBATE.number("weakPointFontSize", 38);
        double statementFont = DEBATE.number("statementFontSize", 32);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, statement.isWeakPoint() ? weakPointFont : statementFont));
        double maxWidth = Math.min(DEBATE.number("statementMaxWidth", 680), view.width() - 2 * DEBATE.number("statementSideMargin", 60));
        Bounds bounds = CanvasText.bounds(gc, text);
        double width = Math.min(bounds.getWidth(), maxWidth);
        double x = currentStatementX;
        long age = debate.getStatementAge();

        int targetStart = statement.targetStart();
        int targetEnd = statement.targetEnd();
        boolean hasTarget = statement.isWeakPoint() && targetStart >= 0 && targetEnd > targetStart;
        var timing = debate.timing();
        long blockAt = timing.blockAt();
        long blockDuration = Math.min(timing.entry(), 124 * MILLIS);
        boolean targetable = debate.isTargetOpen();
        double baseline = lastBaseline;
        double opacity = 1;
        if (!correctHitActive) {
            double drift = progress(age - timing.entry(), Math.max(1, timing.fadeFrom() - timing.entry()));
            DebateMotionSample motion = entrance.at(progress(age, timing.entry()), drift,
                    progress(age - timing.fadeFrom(), NonStopDebate.STATEMENT_EXIT));
            double lane = DEBATE.number("statementFirstLane", 0.14) + DEBATE.number("statementLaneSpacing", 0.16) * Math.floorMod(statementSeed, 3);
            double homeX = Math.max(DEBATE.number("statementMinX", 58), (GameViewport.BASE_WIDTH - width) * lane + DEBATE.number("statementXOffset", 22));
            double homeY = DEBATE.number("statementBaseline", 274) + DEBATE.number("statementBaselineSpacing", 22) * Math.floorMod(statementSeed >>> 6, 3);
            x = homeX + motion.x();
            baseline = homeY + motion.y();
            long contactAge = now - bulletShotStartedAt - BULLET_FLIGHT;
            if (bulletShotActive && struckStatement == statement && contactAge >= 0 && contactAge < 145 * MILLIS) {
                double recovery = progress(contactAge, 145 * MILLIS);
                x -= 12 * Math.cos(recovery * 7) * (1 - recovery) * (1 - recovery);
            }
            opacity = motion.opacity();
            statementPose = new DebatePose(x + width / 2, baseline - bounds.getHeight() / 3, motion.angle());
        }

        currentStatementX = x;
        currentStatementY = baseline + bounds.getMinY();
        double textScale = width / Math.max(1, bounds.getWidth());
        if (hasTarget) {
            targetLeft = x + CanvasText.bounds(gc, text.substring(0, targetStart)).getWidth() * textScale;
            targetRight = x + CanvasText.bounds(gc, text.substring(0, targetEnd)).getWidth() * textScale;
        }
        currentStatementW = targetable && hasTarget ? width : 0;
        lastBaseline = baseline;
        lastMaxWidth = maxWidth;
        if (interrupted != null && age < timing.entry() && interruptedMaxWidth > 0) {
            double p = progress(age, timing.entry());
            double shunt = p * p;
            double dx = -96 * shunt;
            double dy = -16 * shunt;
            outgoingPose = interruptedPose.shifted(dx, dy, -5 * shunt);
            gc.save();
            gc.setGlobalAlpha((1 - p) * gc.getGlobalAlpha());
            outgoingPose.apply(gc);
            gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, interrupted.isWeakPoint() ? weakPointFont : statementFont));
            gc.setLineWidth(8);
            gc.setStroke(Color.BLACK);
            gc.setFill(Color.WHITE);
            String previous = interrupted.getText() == null ? "" : interrupted.getText();
            double previousX = interruptedX + dx;
            double previousY = interruptedY + dy;
            Bounds previousBounds = CanvasText.bounds(gc, previous);
            outgoingLeft = previousX;
            outgoingRight = previousX + Math.min(previousBounds.getWidth(), interruptedMaxWidth);
            outgoingTop = previousY + previousBounds.getMinY();
            outgoingBottom = previousY + previousBounds.getMaxY();
            gc.strokeText(previous, previousX, previousY, interruptedMaxWidth);
            gc.fillText(previous, previousX, previousY, interruptedMaxWidth);
            gc.restore();
        }
        currentStatementH = bounds.getHeight();
        gc.save();
        statementPose.apply(gc);
        double sceneAlpha = gc.getGlobalAlpha();
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(8);
        gc.setFill(Color.WHITE);
        long fractureAge = now - bulletShotStartedAt - BULLET_FLIGHT - TruthBulletEffects.CONTACT_MILLIS * MILLIS;
        if (!correctHitActive || fractureAge < 0) {
            int split = targetStart > 0 ? targetStart : text.stripTrailing().lastIndexOf(' ');
            gc.save();
            gc.setGlobalAlpha(sceneAlpha * opacity);
            double blockAlpha = 1 - Math.pow(1 - progress(age - blockAt, blockDuration), 2);
            visibleTextWidth = opacity > 0 ? width : 0;
            if (blockAt > 0 && blockAlpha < 1) {
                String prefix = split > 0 ? text.substring(0, split) : "";
                double prefixWidth = CanvasText.bounds(gc, prefix).getWidth() * textScale;
                if (prefixWidth > 0) {
                    gc.strokeText(prefix, x, baseline, prefixWidth);
                    gc.fillText(prefix, x, baseline, prefixWidth);
                }
                if (blockAlpha > 0 && width > prefixWidth) {
                    String tail = text.substring(Math.max(0, split));
                    gc.setGlobalAlpha(sceneAlpha * opacity * blockAlpha);
                    gc.strokeText(tail, x + prefixWidth, baseline, width - prefixWidth);
                    gc.fillText(tail, x + prefixWidth, baseline, width - prefixWidth);
                } else {
                    visibleTextWidth = opacity > 0 ? prefixWidth : 0;
                }
            } else {
                gc.strokeText(text, x, baseline, maxWidth);
                gc.fillText(text, x, baseline, maxWidth);
            }
            if (hasTarget && age >= blockAt) {
                gc.setGlobalAlpha(sceneAlpha * opacity * blockAlpha);
                boolean aimed = isCursorOnCurrentStatement(statement);
                double cue = progress(age - timing.revealAt(), 105 * MILLIS);
                boolean closed = age >= timing.activeUntil() && !correctHitActive;
                Color highlight = statement.isAgreement() ? Color.DEEPSKYBLUE : Color.GOLD;
                gc.setLineWidth(aimed ? 12 : 8);
                gc.setFill(aimed ? highlight.interpolate(Color.WHITE, .3)
                        : Color.IVORY.interpolate(highlight, closed ? .48 : .64 + .36 * cue));
                drawDebateText(gc, text, x, baseline, maxWidth, targetLeft, targetRight);
                if (!closed) gc.fillRect(targetLeft, baseline + 8, (targetRight - targetLeft) * cue, aimed ? 3 : 2);
            }
            gc.restore();
        } else if (fractureAge < 490 * MILLIS) {
            double t = progress(fractureAge, 490 * MILLIS);
            double left = x - 5, top = currentStatementY - 6;
            double band = (width + 10) / 7, height = currentStatementH + 12;
            double strikeX = statementPose.toLocal(bulletTargetX, bulletTargetY).getX();
            for (int i = 0; i < 7; i++) {
                double start = left + i * band, center = start + band / 2;
                double tilt = (i % 3 - 1) * 10;
                gc.save();
                gc.setGlobalAlpha(sceneAlpha * (1 - t * t));
                gc.translate(center + ((center - strikeX) * .48 - 48) * t,
                        top + height / 2 + (118 * t - 65 - 15 * (i % 3)) * t);
                gc.rotate((i % 2 == 0 ? -1 : 1) * (10 + i * 4) * t);
                gc.translate(-center, -top - height / 2);
                gc.beginPath();
                gc.moveTo(start, top);
                gc.lineTo(start + band, top);
                gc.lineTo(start + band + (i == 6 ? 0 : ((i + 1) % 3 - 1) * 10), top + height);
                gc.lineTo(start + (i == 0 ? 0 : tilt), top + height);
                gc.closePath();
                gc.clip();
                gc.strokeText(text, x, baseline, maxWidth);
                gc.fillText(text, x, baseline, maxWidth);
                if (hasTarget) {
                    gc.setFill(statement.isAgreement() ? Color.DEEPSKYBLUE : Color.GOLD);
                    drawDebateText(gc, text, x, baseline, maxWidth, targetLeft, targetRight);
                    gc.setFill(Color.WHITE);
                }
                gc.restore();
            }
        }
        gc.restore();
    }

    private static void drawDebateText(GraphicsContext gc, String text, double x, double baseline,
                                       double maxWidth, double left, double right) {
        gc.save();
        gc.beginPath();
        gc.rect(left, baseline - 58, right - left, 77);
        gc.clip();
        gc.strokeText(text, x, baseline, maxWidth);
        gc.fillText(text, x, baseline, maxWidth);
        gc.restore();
    }

    public static boolean isCursorOnCurrentStatement(NonStopDebateStatement statement) {
        if (lastStatement != statement || currentStatementW <= 0) return false;
        Point2D cursor = statementPose.toLocal(mouseX, mouseY);
        return cursor.getX() >= targetLeft - 3
                && cursor.getX() <= targetRight + 3
                && onStatementHeight(cursor.getY());
    }

    public static boolean isCursorOnDebateText(NonStopDebateStatement statement) {
        if (lastStatement != statement) return false;
        if (cursorOnVisibleText()) return true;
        if (outgoingRight <= outgoingLeft) return false;
        Point2D cursor = outgoingPose.toLocal(mouseX, mouseY);
        return cursor.getX() >= outgoingLeft && cursor.getX() <= outgoingRight
                && cursor.getY() >= outgoingTop && cursor.getY() <= outgoingBottom;
    }

    private static boolean cursorOnVisibleText() {
        if (visibleTextWidth <= 0) return false;
        Point2D cursor = statementPose.toLocal(mouseX, mouseY);
        return cursor.getX() >= currentStatementX && cursor.getX() <= currentStatementX + visibleTextWidth
                && onStatementHeight(cursor.getY());
    }

    private static boolean onStatementHeight(double y) {
        return y >= currentStatementY && y <= currentStatementY + currentStatementH;
    }

    public static boolean hasAimPosition() {
        return Double.isFinite(mouseX) && Double.isFinite(mouseY);
    }

    private static void drawCursor(GraphicsContext gc) {
        if (!hasAimPosition()) return;
        if (cursor == null) {
            gc.setStroke(Color.WHITE);
            gc.strokeOval(mouseX - 10, mouseY - 10, 20, 20);
            return;
        }

        double scale = DEBATE.number("cursorWidth", 150) / cursor.getWidth();
        double hotspotX = DEBATE.number("cursorHotspotX", 68);
        double hotspotY = DEBATE.number("cursorHotspotY", 61);
        gc.drawImage(cursor, mouseX - hotspotX * scale, mouseY - hotspotY * scale,
                cursor.getWidth() * scale, cursor.getHeight() * scale);
    }

    private static void drawSpeakerName(GraphicsContext gc, String speaker, GameViewport view) {
        if (speaker == null || speaker.isBlank()) {
            speaker = "???";
        }

        String[] parts = speaker.strip().split("\\s+", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";

        gc.setFill(Color.rgb(120, 255, 255));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        double x = view.left() + TRIAL.number("speakerLeft", 50);
        double baseline = view.bottom() - TRIAL.number("speakerBottom", 200);
        double width = TRIAL.number("speakerWidth", 88);
        gc.fillText(firstName, x, baseline, width);
        gc.fillText(lastName, x, baseline + TRIAL.number("speakerLineGap", 28), width);
    }

    private static void drawHelpText(GraphicsContext gc, GameViewport view) {
        gc.save();
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.fillText("ENTER · F AUTO · B LOG", view.right() - TRIAL.number("dialogueHelpRight", 149), view.bottom() - TRIAL.number("dialogueHelpBottom", 15));
        gc.restore();
    }

    private static void drawTruthBullets(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        TruthBullet selected = trialManager.getSelectedTruthBullet();

        if (selected == null) {
            return;
        }

        String title = selected.getTitle();

        double descriptionX = view.left() + DEBATE.number("evidenceDescriptionLeft", 32);
        double descriptionY = view.top() + DEBATE.number("evidenceDescriptionTop", 70);
        double descriptionWidth = DEBATE.number("evidenceDescriptionWidth", 295);
        gc.setFill(Color.rgb(16, 14, 24, .87));
        gc.fillRoundRect(descriptionX, descriptionY, descriptionWidth, DEBATE.number("evidenceDescriptionHeight", 50), 8, 8);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.setFill(Color.WHITE);
        CanvasText.wrap(gc, selected.getDescription(), descriptionX + 11, descriptionY + 20, descriptionWidth - 25, 18);

        double centerX = view.left() + DEBATE.number("evidenceTitleLeft", 185);
        double centerY = view.bottom() - DEBATE.number("evidenceTitleBottom", 80);
        if (debateFrame == null) {
            gc.setFill(Color.rgb(16, 14, 24, .92));
            gc.fillRoundRect(centerX - 12, centerY - 20, DEBATE.number("evidenceTitleFallbackWidth", 295), 36, 8, 8);
        }

        gc.save();
        gc.translate(centerX + 95, centerY);
        gc.rotate(DEBATE.number("evidenceTitleAngle", -4));

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(6);
        gc.strokeText(title, -95, 8);

        gc.setFill(Color.WHITE);
        gc.fillText(title, -95, 8);

        gc.restore();
    }

    private static void drawPortrait(GraphicsContext gc, GameViewport view, String speaker, String poseId) {
        Image portrait = PortraitLoader.load(speaker, poseId);
        if (portrait != null) {
            view.portrait(gc, portrait, TRIAL.number("portraitWidthRatio", 0.86), TRIAL.number("portraitHeightRatio", 0.84),
                    TRIAL.number("portraitCenterX", 400), TRIAL.number("portraitBottom", 50));
        }
    }

    private static Color getDialogueColor(DialogueType type) {
        return switch (type == null ? DialogueType.NORMAL : type) {
            case NORMAL, SPEECH, NARRATION -> Color.WHITE;
            case THOUGHTS, THOUGHT -> Color.DEEPSKYBLUE;
            case IMPORTANT -> Color.GOLD;
            case HELP -> Color.LIGHTGREEN;
        };
    }

    private static void drawTrialStatusUI(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        drawTimeUI(gc, trialManager, view.left() + TRIAL.number("timerLeft", 35), view.top() + TRIAL.number("timerTop", 25));
        drawHealth(gc, trialManager, view);
    }

    private static void drawTimeUI(GraphicsContext gc, TrialManager trialManager, double x, double y) {
        int timeLeft = trialManager.getTimeLeft();
        int maxTime = trialManager.getMaxTime();

        double w = TRIAL.number("timerWidth", 230);
        double h = TRIAL.number("timerHeight", 36);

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
        double labelBaseline = y + (h + 12) / 2;
        gc.fillText("TIME", x + 12, labelBaseline);

        double barX = x + TRIAL.number("timerBarLeft", 72);
        double barY = y + h / 4;
        double barW = Math.max(0, x + w - barX - TRIAL.number("timerBarRight", 13));
        double barH = h / 2;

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
        gc.fillText(String.valueOf(timeLeft), barX + barW * 52 / 145, labelBaseline);
    }

    private static void drawHealth(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        double percent = (double) trialManager.getHealth() / trialManager.getMaxHealth();
        percent = Math.max(0, Math.min(1, percent));

        double x = view.right() - TRIAL.number("healthRight", 307);
        double y = view.top() + TRIAL.number("healthTop", 21);
        double w = TRIAL.number("healthWidth", 240);
        double h = TRIAL.number("healthHeight", 8);

        gc.save();
        gc.translate(x,y);

        gc.rotate(TRIAL.number("healthAngle", 13));

        gc.setFill(Color.rgb(30, 30, 40, 0.9));
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.rgb(255, 0, 210));
        gc.fillRect(0, 0, w * percent, h);

        gc.setFill(Color.PINK);
        gc.fillRect(0, 0, w * percent, 2);
        gc.restore();
    }
}
