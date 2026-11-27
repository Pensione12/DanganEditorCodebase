package org.example.Trial;

import org.example.States.SpriteStates;

import java.util.List;

/** A rebuttal duel with rounds of cuttable arguments and one decisive claim. */
public final class SlashRebuttal {
    private static final int DEFAULT_LINE_MILLIS = 3_800;
    private static final int DEFAULT_TARGET_MILLIS = 4_700;
    private static final double TARGET_OPENS = .18;
    private static final double TARGET_CLOSES = .90;
    private static final double CUT_ADVANTAGE = .14;
    private static final double DEFLECTED_ADVANTAGE = -.24;
    private static final double MISSED_PASS_ADVANTAGE = -.21;

    public enum Strike {
        MISS, PARTIAL, CUT, DEFLECTED, SUCCESS
    }

    public record Line(String text, String speaker, String target, String evidenceId,
                       Integer durationMs, SpriteStates emotion, Integer cuts) {
        public boolean isWeakPoint() {
            return target != null;
        }

        public int targetStart() {
            return text == null || target == null ? -1 : text.indexOf(target);
        }

        public int targetEnd() {
            int start = targetStart();
            return start < 0 ? start : start + target.length();
        }

        private int requiredCuts() {
            return cuts == null ? 1 : cuts;
        }

        private boolean isValid() {
            if (text == null || text.isBlank() || (durationMs != null && durationMs <= 0)) {
                return false;
            }
            int sections = requiredCuts();
            if (sections < 1 || sections > 8 || sections > text.strip().split("(?U)\\s+").length) {
                return false;
            }
            if (!isWeakPoint()) return evidenceId == null;
            return sections == 1 && !target.isBlank() && targetStart() >= 0
                    && evidenceId != null && !evidenceId.isBlank();
        }

        private long durationNanos() {
            int millis = durationMs == null ? (isWeakPoint() ? DEFAULT_TARGET_MILLIS : DEFAULT_LINE_MILLIS)
                    : durationMs;
            return millis * 1_000_000L;
        }
    }

    private record Round(List<Line> lines, String reply) {}

    private List<Line> lines = List.of();
    private List<Round> rounds = List.of();
    private transient int roundIndex;
    private transient int lineIndex;
    private transient int cutSections;
    private transient double advantage;
    private transient String interlude;
    private transient long lineAge;
    private transient long lastTick;
    private transient boolean clockRunning;
    private transient boolean finished;

    public boolean validate() {
        int roundCount = getRoundCount();
        if (roundCount == 0) return false;
        for (int r = 0; r < roundCount; r++) {
            List<Line> roundLines = linesForRound(r);
            if (roundLines.isEmpty()) return false;
            boolean finalRound = r == roundCount - 1;
            if (!finalRound && (rounds.get(r).reply() == null || rounds.get(r).reply().isBlank())) return false;
            for (int i = 0; i < roundLines.size(); i++) {
                Line line = roundLines.get(i);
                boolean finalLine = finalRound && i == roundLines.size() - 1;
                if (line == null || !line.isValid() || line.isWeakPoint() != finalLine) return false;
            }
        }
        return true;
    }

    public Line getCurrentLine() {
        List<Line> current = linesForRound(roundIndex);
        return lineIndex < current.size() ? current.get(lineIndex) : null;
    }

    public int getRoundIndex() {
        return roundIndex;
    }

    public int getRoundCount() {
        if (hasRounds()) return rounds.size();
        return lines == null || lines.isEmpty() ? 0 : 1;
    }

    public int getLineIndex() {
        return lineIndex;
    }

    public int getLineCount() {
        return linesForRound(roundIndex).size();
    }

    public String getInterlude() {
        return interlude;
    }

    public boolean continueRound() {
        if (interlude == null) return false;
        interlude = null;
        roundIndex++;
        beginLine(0);
        return true;
    }

    public double getAdvantage() {
        return advantage;
    }

    public int getRequiredCuts() {
        Line line = getCurrentLine();
        return line == null ? 0 : line.requiredCuts();
    }

    public int getCutCount() {
        return Integer.bitCount(cutSections);
    }

    public boolean isSectionCut(int section) {
        return section >= 0 && section < getRequiredCuts() && (cutSections & (1 << section)) != 0;
    }

    public String getRequiredEvidenceId() {
        List<Line> lastRound = linesForRound(getRoundCount() - 1);
        return lastRound.isEmpty() ? null : lastRound.getLast().evidenceId();
    }

    public double getLineProgress() {
        Line line = getCurrentLine();
        return line == null ? 0 : lineAge / (double) line.durationNanos();
    }

    public boolean isTargetOpen() {
        Line line = getCurrentLine();
        double progress = getLineProgress();
        return !finished && interlude == null && line != null && line.isWeakPoint()
                && progress >= TARGET_OPENS && progress < TARGET_CLOSES;
    }

    public boolean isFinished() {
        return finished;
    }

    public void reset() {
        roundIndex = 0;
        advantage = 0;
        interlude = null;
        finished = false;
        beginLine(0);
    }

    public void pauseClock() {
        clockRunning = false;
    }

    public void tick(long nowNanos) {
        Line line = getCurrentLine();
        if (finished || interlude != null || line == null) return;

        if (clockRunning) {
            long duration = line.durationNanos();
            long elapsed = Math.max(0, nowNanos - lastTick);
            long nextAge = lineAge + elapsed % duration;
            long passes = elapsed / duration + nextAge / duration;
            lineAge = nextAge % duration;
            if (passes > 0) shiftAdvantage(Math.min(passes, 5) * MISSED_PASS_ADVANTAGE);
        }
        lastTick = nowNanos;
        clockRunning = true;
    }

    public Strike strike(int section, boolean hitTarget, String evidenceId) {
        Line line = getCurrentLine();
        if (finished || interlude != null || line == null || section < 0
                || section >= line.requiredCuts() || isSectionCut(section)) return Strike.MISS;

        if (line.isWeakPoint()) {
            if (!hitTarget || !isTargetOpen() || !line.evidenceId().equals(evidenceId)) {
                shiftAdvantage(DEFLECTED_ADVANTAGE);
                return Strike.DEFLECTED;
            }
            advantage = 1;
            finished = true;
            pauseClock();
            return Strike.SUCCESS;
        }

        cutSections |= 1 << section;
        shiftAdvantage(CUT_ADVANTAGE);
        if (getCutCount() < line.requiredCuts()) return Strike.PARTIAL;
        if (lineIndex + 1 < getLineCount()) {
            beginLine(lineIndex + 1);
        } else {
            interlude = rounds.get(roundIndex).reply();
            pauseClock();
        }
        return Strike.CUT;
    }

    private boolean hasRounds() {
        return rounds != null && !rounds.isEmpty();
    }

    private List<Line> linesForRound(int round) {
        if (round < 0 || round >= getRoundCount()) return List.of();
        if (!hasRounds()) return lines;
        Round entry = rounds.get(round);
        return entry == null || entry.lines() == null ? List.of() : entry.lines();
    }

    private void beginLine(int index) {
        lineIndex = index;
        lineAge = 0;
        cutSections = 0;
        pauseClock();
    }

    private void shiftAdvantage(double delta) {
        advantage = Math.clamp(advantage + delta, -1, 1);
    }
}