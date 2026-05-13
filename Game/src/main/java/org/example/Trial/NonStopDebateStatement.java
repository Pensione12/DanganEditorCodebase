package org.example.Trial;

import org.example.States.SpriteStates;

/**
 * Represents a statement in nonstopdebate
 * A statement can have a contractiction or cant, it is not obligatory
 */
public class NonStopDebateStatement {

    private String speaker;
    private String text;
    private String contradictionEvidenceId;
    private boolean weakPoint;
    private SpriteStates emotion;

    /**
     * Constuctor for NonStopDebateStanement
     *
     * @param speaker                 name of who is speaking
     * @param text                    text of the statement
     * @param contradictionEvidenceId ID of the correct evidence that contradicts the statement
     * @param weakPoint               true if the statement contains a contradiction point
     */
    public NonStopDebateStatement(String speaker, String text, String contradictionEvidenceId, boolean weakPoint) {
        this.speaker = speaker;
        this.text = text;
        this.contradictionEvidenceId = contradictionEvidenceId;
        this.weakPoint = weakPoint;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }

    String getContradictionEvidenceId() {
        return contradictionEvidenceId;
    }

    public boolean isWeakPoint() {
        return weakPoint;
    }

    public SpriteStates getEmotion() {
        return emotion;
    }
}
