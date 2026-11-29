package org.example.UI.View.Renderers.HUD;

import javafx.scene.canvas.GraphicsContext;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import org.example.UI.View.GameViewport;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.Dialogue.DialogueLine;
import org.example.Map.Characters.GameMapCharacter;
import org.example.States.DialogueType;
import org.example.States.TrialState;
import org.example.Trial.NonStopDebate;
import org.example.Trial.NonStopDebateStatement;
import org.example.Trial.TrialManager;
import org.example.Trial.TruthBullet;
import org.example.World.GameWorld;
import org.example.Trial.Choice;
import org.example.utils.ImageLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private static final Logger LOG = LoggerFactory.getLogger(TrialHUDRenderer.class);

    private static final Image trialHudImage = ImageLoader.load("/GameAssets/HUD/trial_hud.png");
    private static final Image trialBackgroundImage = ImageLoader.load("/GameAssets/HUD/trial_background.jpg");
    private static final Image decoImage = ImageLoader.load("/GameAssets/HUD/deco.png");
    private static final Image cursorCrossImage = ImageLoader.load("/GameAssets/HUD/the cross.png");
    private static final Image counterFace = ImageLoader.load("/GameAssets/HUD/counter_face.png");
    private static final Image counterImage = ImageLoader.load("/GameAssets/HUD/counter.png");
    private static final Image nonstopHudImage = ImageLoader.load("/GameAssets/HUD/nonstopdebatehud.png");
    private static final Image breakImage = ImageLoader.load("/GameAssets/HUD/break.png");

    private static final long MILLIS = 1_000_000L;
    private static final long STATEMENT_EXIT = 150 * MILLIS;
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
    private static long statementStartedAt;
    private static long statementHoldDuration;
    private static int statementSeed;
    private static DebateMotion.Entrance entrance = DebateMotion.Entrance.SNAP;
    private static DebateMotion.Pose statementPose = new DebateMotion.Pose(0, 0, 0);
    private static DebateMotion.Pose interruptedPose;
    private static boolean speakerChanged;
    private static NonStopDebateStatement interrupted;
    private static double interruptedX, interruptedY, interruptedMaxWidth, lastBaseline, lastMaxWidth;
    private static double mouseX = Double.NaN;
    private static double mouseY = Double.NaN;
    private static double targetLeft, targetRight;
    private static long caseFileOpenedAt;
    private static double currentStatementX;
    private static double currentStatementY;
    private static double currentStatementW;
    private static double visibleTextWidth;
    private static double outgoingLeft, outgoingRight, outgoingTop, outgoingBottom;
    private static DebateMotion.Pose outgoingPose;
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
        view.cover(gc, trialBackgroundImage);
        drawDeco(gc, now);

        TrialManager trialManager = world.getTrialManager();
        trialManager.tickArgumentRound(now);
        boolean failed = trialManager.hasFailed();
        Object screen = failed ? Overlay.FAILURE : trialManager.isCaseFileOpen() ? Overlay.FILE : trialManager.getCurrentStep();
        if (screen != previousScreen) {
            previousScreen = screen;
            screenChangedAt = now;
        }
        if (!trialManager.isCaseFileOpen() && caseFileOpenedAt != 0) {
            statementStartedAt += now - caseFileOpenedAt;
            caseFileOpenedAt = 0;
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
            if (caseFileOpenedAt == 0) caseFileOpenedAt = now;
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
        double width = 610;
        double left = center - width / 2;
        double top = GameViewport.BASE_HEIGHT / 2.0 - 106;
        String verdict = trial.getHealth() <= 0 ? "Insufficient evidence" : "Time expired";

        gc.save();
        gc.setFill(Color.rgb(9, 6, 14, .73));
        gc.fillRect(view.left(), view.top(), view.width(), view.height());
        gc.setFill(Color.rgb(29, 19, 39, .97));
        gc.fillRoundRect(left, top, width, 212, 22, 22);
        gc.setStroke(REJECTED_COLOR);
        gc.setLineWidth(2);
        gc.strokeRoundRect(left, top, width, 212, 22, 22);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(REJECTED_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 16));
        gc.fillText("TRIAL SUSPENDED", center, top + 52);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 40));
        gc.fillText(verdict, center, top + 109);
        gc.setStroke(Color.rgb(255, 120, 156, .35));
        gc.strokeLine(left + 37, top + 140, left + width - 37, top + 140);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("ENTER  Retry trial", center - 127, top + 178);
        gc.fillText("ESC  Return to map", center + 127, top + 178);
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
        drawCurrentSpeakerSprite(gc, world, curLine, view);
        gc.restore();
        drawTrialHudImage(gc, view);
        if (curLine.getType() != DialogueType.NARRATION) drawSpeakerName(gc, curLine.getSpeaker(), view);
        gc.setFill(getDialogueColor(curLine.getType()));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        if (world.getDialogueManager().playback().draw(gc,
                view.left() + 116, view.bottom() - 109, view.width() - 265, 76, now)) {
            drawHelpText(gc, view);
        }
    }

    private static void drawChoiceBar(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        List<Choice> choices = trialManager.getCurrentChoices();

        if (choices == null || choices.isEmpty()) {
            return;
        }

        int selected = trialManager.getSelectedChoiceIndex();

        double boxW = Math.min(820, view.width() - 150);
        double optionH = 52;
        double gap = 12;

        double startX = (GameViewport.BASE_WIDTH - boxW) / 2.0;
        double startY = view.bottom() - 270;

        String question = trialManager.getChoiceQuestion();

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));

        if (question != null && !question.isBlank()) {
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(5);
            gc.strokeText(question, startX, startY - 28, boxW);

            gc.setFill(Color.WHITE);
            gc.fillText(question, startX, startY - 28, boxW);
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

            gc.fillText(choices.get(i).getText(), startX + 65, y + 34, boxW - 95);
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
        if (debate != null && !correctHitActive) updateDebateStatement(trial, debate, now);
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
                    ? 1 - progress(now - statementStartedAt, entrance.duration) : 0;
            gc.translate(16 * accent * accent, 0);
            gc.setGlobalAlpha(1 - .18 * accent);
            drawDebateSpeakerSprite(gc, world, debate.getCurrentStatement(), view);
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
        // Stay inside each atlas cell so linear filtering cannot sample its opaque teal gutter.
        gc.drawImage(counterImage, 521, 578, 459, 547,
                view.left() - 20, view.top() - view.height() / 6, view.width() + 40, view.height() * 7 / 6);
        double wordWidth = Math.min(view.width() * .65, view.height() * 1.04);
        double wordHeight = wordWidth * 590 / 790;
        gc.drawImage(counterImage, 21, 1151, 790, 590, view.left() + 10,
                288 - wordHeight / 2, wordWidth, wordHeight);
        double faceSize = Math.min(view.height() * 1.17, view.width() * .91);
        gc.save();
        gc.translate(view.right() - faceSize * .29, 330);
        gc.rotate(-8);
        gc.drawImage(counterFace, -faceSize / 2, -faceSize / 2, faceSize, faceSize);
        gc.restore();
        gc.restore();
    }

    private static void drawBreak(GraphicsContext gc, GameViewport view, double exit) {
        gc.save();
        gc.setFill(Color.rgb(0, 0, 0, .80));
        gc.fillRect(view.left() - 20, view.top(), view.width() + 40, view.height());
        double size = .75 + exit * .35;
        double w = 560 * size, h = 85 * size;
        double x = 400 - w / 2, y = 292.5 - h / 2;
        gc.setGlobalAlpha(.85 * Math.min(1, exit * 2));
        gc.setFill(Color.rgb(0, 0, 0, .9));
        gc.fillRoundRect(x - 80, y - 60, w + 160, h + 120, 24, 24);
        gc.drawImage(breakImage, 10, 2100, 950, 85, x, y, w, h);
        gc.restore();
    }

    private static void drawShotFeedback(GraphicsContext gc, GameViewport view, long impactAge) {
        double appear = progress(impactAge, 100 * MILLIS);
        double exit = progress(impactAge - (REJECTED_DURATION - 150 * MILLIS), 150 * MILLIS);
        double width = 350;
        double x = (GameViewport.BASE_WIDTH - width) / 2;
        double y = view.bottom() - 205 + (1 - appear) * 12;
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
        double x = view.right() - 355;
        double y = view.bottom() - 76;
        gc.setFill(Color.rgb(16, 14, 24, .92));
        gc.fillRoundRect(x, y, 328, 35, 8, 8);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.fillText("E  Case file     TAB  Evidence     SPACE  Fire", x + 13, y + 23, 302);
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
        view.frame(gc, trialHudImage, 172, 132, 110, 138);
    }

    private static void drawNonstopHudImage(GraphicsContext gc, GameViewport view) {
        view.frame(gc, nonstopHudImage, 472, 315, 102, 164);
    }

    private static void drawDeco(GraphicsContext gc, long now) {
        gc.save();
        gc.translate(400, 500);
        gc.rotate((now % (30_000 * MILLIS)) * 360 / (30_000.0 * MILLIS));
        gc.drawImage(decoImage, -500, -500, 1000, 1000);
        gc.restore();
    }

    private record StatementTiming(long blockAt, long revealAt, long activeUntil, long fadeFrom, long transitionAt) {}

    private static StatementTiming statementTiming(NonStopDebate debate, NonStopDebateStatement statement) {
        long blockAt = statement.showTargetAt(statement.hesitates() ? 280 : 0) * MILLIS;
        long revealAt = statement.activeFrom((int) ((entrance.duration + blockAt) / MILLIS)) * MILLIS;
        int durationMs = debate.statementDurationMs();
        int defaultEnd = durationMs > 0 ? Math.max(0, durationMs - 150) : (int) ((revealAt + statementHoldDuration) / MILLIS);
        long activeUntil = Math.max(revealAt, statement.activeUntil(defaultEnd) * MILLIS);
        long transitionAt = durationMs > 0 ? durationMs * MILLIS
                : activeUntil + (debate.nextStatementInterrupts() ? 0 : STATEMENT_EXIT);
        long fadeFrom = durationMs > 0 ? Math.max(activeUntil, transitionAt - STATEMENT_EXIT) : activeUntil;
        return new StatementTiming(blockAt, revealAt, activeUntil, fadeFrom, transitionAt);
    }

    private static void updateDebateStatement(TrialManager trial, NonStopDebate debate, long now) {
        NonStopDebateStatement statement = debate.getCurrentStatement();
        if (statement == null) return;
        if (statement != lastStatement) {
            beginDebateStatement(statement, now);
            return;
        }
        long endsAt = statementTiming(debate, statement).transitionAt();
        if (now - statementStartedAt >= endsAt) {
            trial.nextDebateStatement();
            beginDebateStatement(debate.getCurrentStatement(), statementStartedAt + endsAt);
        }
    }

    private static void beginDebateStatement(NonStopDebateStatement statement, long startedAt) {
        speakerChanged = lastStatement == null || !Objects.equals(lastStatement.getSpeaker(), statement.getSpeaker());
        interrupted = statement.interrupts() && statement != lastStatement ? lastStatement : null;
        interruptedX = currentStatementX;
        interruptedY = lastBaseline;
        interruptedMaxWidth = lastMaxWidth;
        interruptedPose = statementPose;
        lastStatement = statement;
        statementStartedAt = startedAt;
        String text = Objects.toString(statement.getText(), "");
        statementSeed = Objects.hash(statement.getSpeaker(), text);
        entrance = DebateMotion.choose(statement, text, statementSeed);
        long readingTime = 1_500 + 27L * text.length();
        statementHoldDuration = Math.clamp(readingTime, 1_800, 2_400) * MILLIS;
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

        gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, statement.isWeakPoint() ? 38 : 32));
        double maxWidth = Math.min(680, view.width() - 120);
        Bounds bounds = CanvasText.bounds(gc, text);
        double width = Math.min(bounds.getWidth(), maxWidth);
        double x = currentStatementX;
        long age = now - statementStartedAt;

        int targetStart = statement.targetStart();
        int targetEnd = statement.targetEnd();
        boolean hasTarget = statement.isWeakPoint() && targetStart >= 0 && targetEnd > targetStart;
        StatementTiming timing = statementTiming(debate, statement);
        long blockAt = timing.blockAt();
        long blockDuration = Math.min(entrance.duration, 124 * MILLIS);
        boolean targetable = age >= timing.revealAt() && age < timing.activeUntil();
        double baseline = lastBaseline;
        double opacity = 1;
        if (!correctHitActive) {
            double drift = progress(age - entrance.duration, Math.max(1, timing.fadeFrom() - entrance.duration));
            DebateMotion.Sample motion = entrance.at(progress(age, entrance.duration), drift,
                    progress(age - timing.fadeFrom(), STATEMENT_EXIT));
            double lane = .14 + .16 * Math.floorMod(statementSeed, 3);
            double homeX = Math.max(58, (GameViewport.BASE_WIDTH - width) * lane + 22);
            double homeY = 274 + 22 * Math.floorMod(statementSeed >>> 6, 3);
            x = homeX + motion.x();
            baseline = homeY + motion.y();
            long contactAge = now - bulletShotStartedAt - BULLET_FLIGHT;
            if (bulletShotActive && struckStatement == statement && contactAge >= 0 && contactAge < 145 * MILLIS) {
                double recovery = progress(contactAge, 145 * MILLIS);
                x -= 12 * Math.cos(recovery * 7) * (1 - recovery) * (1 - recovery);
            }
            opacity = motion.opacity();
            statementPose = new DebateMotion.Pose(x + width / 2, baseline - bounds.getHeight() / 3, motion.angle());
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
        if (interrupted != null && age < entrance.duration && interruptedMaxWidth > 0) {
            double p = progress(age, entrance.duration);
            double shunt = p * p;
            double dx = -96 * shunt;
            double dy = -16 * shunt;
            outgoingPose = interruptedPose.shifted(dx, dy, -5 * shunt);
            gc.save();
            gc.setGlobalAlpha((1 - p) * gc.getGlobalAlpha());
            outgoingPose.apply(gc);
            gc.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, interrupted.isWeakPoint() ? 38 : 32));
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
        double scale = 150 / cursorCrossImage.getWidth();
        // The visible cross is offset within the transparent source image.
        double hotspotX = 68;
        double hotspotY = 61;
        gc.drawImage(cursorCrossImage, mouseX - hotspotX * scale, mouseY - hotspotY * scale,
                cursorCrossImage.getWidth() * scale, cursorCrossImage.getHeight() * scale);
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

        gc.fillText(firstName, view.left() + 50, view.bottom() - 200, 88);
        gc.fillText(lastName, view.left() + 50, view.bottom() - 172, 88);
    }

    private static void drawHelpText(GraphicsContext gc, GameViewport view) {
        gc.save();
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.fillText("ENTER · F AUTO", view.right() - 149, view.bottom() - 15);
        gc.restore();
    }

    private static void drawTruthBullets(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        TruthBullet selected = trialManager.getSelectedTruthBullet();

        if (selected == null) {
            return;
        }

        String title = selected.getTitle();

        gc.setFill(Color.rgb(16, 14, 24, .87));
        gc.fillRoundRect(view.left() + 32, view.top() + 70, 295, 50, 8, 8);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        gc.setFill(Color.WHITE);
        CanvasText.wrap(gc, selected.getDescription(), view.left() + 43, view.top() + 90, 270, 18);

        double centerX = view.left() + 280;
        double centerY = view.bottom() - 80;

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

    private static void drawCurrentSpeakerSprite(GraphicsContext gc, GameWorld world, DialogueLine line, GameViewport view) {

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

        view.portrait(gc, sprite);
    }

    private static void drawDebateSpeakerSprite(GraphicsContext gc,
                                                GameWorld world,
                                                NonStopDebateStatement statement, GameViewport view) {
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

    private static void drawTrialStatusUI(GraphicsContext gc, TrialManager trialManager, GameViewport view) {
        double x = 35;
        double y = 25;

        drawTimeUI(gc, trialManager, view.left() + x, view.top() + y);
        gc.save();
        gc.translate(-view.left(), view.top());
        drawHealth(gc, trialManager);
        gc.restore();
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

        double x = 493;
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

        gc.setFill(Color.PINK);
        gc.fillRect(0, 0, w * percent, 2);
        gc.restore();
    }
}
