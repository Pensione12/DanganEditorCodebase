package org.example.Trial;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Nonstop Debate sequence in a class trial
 *
 * A debate contains multiple statements, one of which
 * must be contradicted using the correct truth bullet
 *
 * If player fails to do so, it will go all over again until
 * player finds it
 */
public class NonStopDebate {

    private final String id;
    private final List<NonStopDebateStatement> statements = new ArrayList<>();
    private int currentStatementIndex = 0;
    private boolean finished = false;

    /**
     * Constuctor for NonStopDebate minigame
     *
     * @param id id for debate
     */
    public NonStopDebate(String id) {
    }

    /**
     * Adds a statement to the debate.
     *
     * @param statement statement to add
     */
    public void addStatement(NonStopDebateStatement statement) {
    }

    public String getId() {
        return id;
    }

    public List<NonStopDebateStatement> getStatements() {
        return statements;
    }

    public NonStopDebateStatement getCurrentStatement() {
    }

    public void nextStatement() {
    }

    public boolean isFinished() {
    }

    /**
     * Resets the debate to the beginning
     * Since its cycled
     */
    public void reset() {
    }

    /**
     * Checks if {@link TruthBullet} is correct one and contractics the statement
     * in order to end debate
     *
     * @param bullet truth bullet selected by the player
     * @return true if the contradiction is correct
     */
    public boolean checkContradiction(TruthBullet bullet) {
    }
}