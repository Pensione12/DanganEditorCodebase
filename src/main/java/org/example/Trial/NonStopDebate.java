package org.example.Trial;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Nonstop Debate sequence in a class trial
 * A debate contains multiple statements, one of which
 * must be contradicted using the correct truth bullet
 * If player fails to do so, it will go all over again until
 * player finds it
 */
public class NonStopDebate {
    private static final Logger LOG = LoggerFactory.getLogger(NonStopDebate.class);

    private final String id;
    private final List<NonStopDebateStatement> statements = new ArrayList<>();
    private int currentStatementIndex = 0;
    private boolean finished = false;
    private record Solution(String targetId, String evidenceId, String nextEventId) {}
    private List<Solution> solutions = List.of();
    private String nextEventId;
    private Integer timeLimitMs;
    private Integer loopMs;
    private List<String> evidenceIds;

    public boolean allowsEvidence(TruthBullet bullet) {
        return evidenceIds == null || evidenceIds.contains(bullet.getEvidenceId());
    }

    public int getTimeLimitMs() { return timeLimitMs == null ? 0 : Math.max(0, timeLimitMs); }

    public int statementDurationMs() {
        var statement = getCurrentStatement();
        if (statement == null) return 0;
        if (loopMs != null && currentStatementIndex == statements.size() - 1 && statement.durationMs() > 0) {
            int preceding = 0;
            for (int i = 0; i < currentStatementIndex; i++) preceding += statements.get(i).durationMs();
            return Math.max(1, loopMs - preceding);
        }
        return statement.durationMs();
    }

    public String getNextEventId() { return nextEventId; }

    public NonStopDebate(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void addStatement(NonStopDebateStatement statement) {
        if (statement != null) {
            statements.add(statement);
        }
    }

    public NonStopDebateStatement getCurrentStatement() {
        if (statements.isEmpty()) {
            return null;
        }

        return statements.get(currentStatementIndex);
    }

    public boolean nextStatementInterrupts() {
        return statements.size() > 1 && statements.get((currentStatementIndex + 1) % statements.size()).interrupts();
    }

    public void nextStatement() {
        LOG.info("INFO: next statement...");
        if (statements.isEmpty() || finished) {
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
        nextEventId = null;
        statements.forEach(NonStopDebateStatement::prepare);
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

        if (statement.getTargetId() != null) {
            for (Solution solution : solutions) {
                if (statement.getTargetId().equals(solution.targetId()) && bullet.getEvidenceId().equals(solution.evidenceId())) {
                    nextEventId = solution.nextEventId();
                    finished = true;
                    return true;
                }
            }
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