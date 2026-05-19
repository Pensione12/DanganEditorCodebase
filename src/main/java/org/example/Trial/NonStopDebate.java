package org.example.Trial;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private static final Logger LOG = LoggerFactory.getLogger(NonStopDebate.class);

    private String id;
    private List<NonStopDebateStatement> statements = new ArrayList<>();
    private int currentStatementIndex = 0;
    private boolean finished = false;
    private String resultDialoguePath;

    public NonStopDebate() {
    }

    public NonStopDebate(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public List<NonStopDebateStatement> getStatements() {
        return statements;
    }

    public int getCurrentStatementIndex() {
        return currentStatementIndex;
    }

    public String getResultDialoguePath() {
        return resultDialoguePath;
    }

    public void addStatement(NonStopDebateStatement statement) {
        if (statement != null) {
            statements.add(statement);
        }
    }

    public NonStopDebateStatement getCurrentStatement() {
        if (statements == null || statements.isEmpty()) {
            return null;
        }

        return statements.get(currentStatementIndex);
    }

    public void nextStatement() {
        LOG.info("INFO: next statement...");
        if (statements == null || statements.isEmpty() || finished) {
            return;
        }

        currentStatementIndex++;

        if (currentStatementIndex >= statements.size()) {
            currentStatementIndex = 0;
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public void reset() {
        currentStatementIndex = 0;
        finished = false;
    }

    public boolean checkContradiction(TruthBullet bullet) {
        LOG.info("INFO: Checking contradiction...");
        if (bullet == null || getCurrentStatement() == null) {
            return false;
        }

        NonStopDebateStatement statement = getCurrentStatement();

        if (!statement.isWeakPoint()) {
            return false;
        }

        if (statement.getContradictionEvidenceId() == null) {
            return false;
        }

        boolean correct = statement.getContradictionEvidenceId().equals(bullet.getEvidenceId());

        if (correct) {
            finished = true;
        }

        return correct;
    }
}