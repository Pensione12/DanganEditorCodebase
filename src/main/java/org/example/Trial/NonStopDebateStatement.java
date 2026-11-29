package org.example.Trial;

import org.example.States.SpriteStates;

/**
 * Represents a statement in nonstopdebate
 * A statement can have a contractiction or cant, it is not obligatory
 */
public class NonStopDebateStatement {
    public enum Entrance {
        SNAP(96), SLIDE(164), LIFT(176), ARC(176), INTERRUPT(128), HESITATE(168);

        final int millis;

        Entrance(int millis) {
            this.millis = millis;
        }
    }

    public Entrance entranceStyle() {
        if (interrupts()) return Entrance.INTERRUPT;
        if (hesitates()) return Entrance.HESITATE;
        String words = java.util.Objects.toString(getText(), "");
        if (words.codePointCount(0, words.length()) <= 24) return Entrance.SNAP;
        if (words.stripTrailing().endsWith("?")) return Entrance.LIFT;
        return switch (Math.floorMod(java.util.Objects.hash(getSpeaker(), words), 3)) {
            case 0 -> Entrance.SLIDE;
            case 1 -> Entrance.ARC;
            default -> Entrance.LIFT;
        };
    }


    private String text;
    private final String contradictionEvidenceId;
    private final boolean weakPoint;
    private SpriteStates emotion;
    private String entrance;
    private record Segment(String text, Integer showAtMs, String targetId, String targetKind,
                           Integer activeFromMs, Integer activeUntilMs) {}
    @com.google.gson.annotations.SerializedName(value = "speaker", alternate = "speakerId")
    private String authoredSpeaker;
    private java.util.List<Segment> segments;
    private Integer startMs;
    private Integer endMs;
    private String targetText;

    void prepare() {
        if (segments == null || segments.isEmpty()) return;
        var combined = new StringBuilder();
        for (Segment segment : segments) {
            String words = java.util.Objects.toString(segment.text(), "");
            if (segment.targetId() != null && targetId == null) {
                targetOffset = combined.length();
                targetId = segment.targetId();
                targetKind = segment.targetKind();
                targetText = words;
                showTargetAtMs = relative(segment.showAtMs());
                activeFromMs = relative(segment.activeFromMs());
                activeUntilMs = relative(segment.activeUntilMs());
            }
            combined.append(words);
        }
        text = combined.toString();
    }

    private Integer relative(Integer value) {
        return value == null ? null : value - (startMs == null ? 0 : startMs);
    }

    public int durationMs() { return startMs == null || endMs == null ? 0 : Math.max(0, endMs - startMs); }
    private transient Integer targetOffset;
    private String targetId;
    private String targetKind;
    private Integer showTargetAtMs;
    private Integer activeFromMs;
    private Integer activeUntilMs;

    public String getTargetId() { return targetId; }
    public boolean isAgreement() { return "AGREE".equals(targetKind); }
    public int targetStart() { return targetOffset != null ? targetOffset : targetText == null || text == null ? 0 : text.indexOf(targetText); }
    public int targetEnd() { return targetText == null ? (text == null ? 0 : text.length()) : targetStart() + targetText.length(); }
    public int showTargetAt(int fallback) { return showTargetAtMs == null ? fallback : Math.max(0, showTargetAtMs); }
    public int activeFrom(int fallback) { return activeFromMs == null ? fallback : Math.max(fallback, activeFromMs); }
    public int activeUntil(int fallback) { return activeUntilMs == null ? fallback : activeUntilMs; }

    public boolean interrupts() {
        return "interrupt".equals(entrance);
    }

    public boolean hesitates() {
        return "hesitate".equals(entrance);
    }

    /**
     * Constuctor for NonStopDebateStanement
     *
     * @param speaker                 name of who is speaking
     * @param text                    text of the statement
     * @param contradictionEvidenceId ID of the correct evidence that contradicts the statement
     * @param weakPoint               true if the statement contains a contradiction point
     */
    public NonStopDebateStatement(String speaker, String text, String contradictionEvidenceId, boolean weakPoint) {
        this.authoredSpeaker = speaker;
        this.text = text;
        this.contradictionEvidenceId = contradictionEvidenceId;
        this.weakPoint = weakPoint;
    }

    public String getSpeaker() {
        return authoredSpeaker;
    }

    public String getText() {
        return text;
    }

    String getContradictionEvidenceId() {
        return contradictionEvidenceId;
    }

    public boolean isWeakPoint() {
        return weakPoint || targetId != null;
    }

    public SpriteStates getEmotion() {
        return emotion;
    }
}
