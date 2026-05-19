package org.example.Trial;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NonStopDebateTest {

    @Test
    void debateCyclesStatementsUntilSolved() {
        NonStopDebate debate = new NonStopDebate("case1");

        NonStopDebateStatement statement1 =
                new NonStopDebateStatement("Shuichi Saihara", "test",
                        null, false);

        NonStopDebateStatement statement2 =
                new NonStopDebateStatement("Nagito Komaeda", "testwhatever", "bloody_knife", true);

        NonStopDebateStatement statement3 =
                new NonStopDebateStatement("Shuichi Saihara", "smth", null, false);

        debate.addStatement(statement1);
        debate.addStatement(statement2);
        debate.addStatement(statement3);

        assertSame(statement1, debate.getCurrentStatement());

        debate.nextStatement();
        assertSame(statement2, debate.getCurrentStatement());

        debate.nextStatement();
        assertSame(statement3, debate.getCurrentStatement());

        debate.nextStatement();
        assertSame(statement1, debate.getCurrentStatement());
    }

    @Test
    void wrongTruthBulletDoesNotFinishDebate() {
        NonStopDebate debate = new NonStopDebate("case1");

        NonStopDebateStatement weakPoint =
                new NonStopDebateStatement("Shuichi Saihara", "Test",
                        "knife", true);
        debate.addStatement(weakPoint);

        Evidence wrongEvidence = new Evidence(
                "notknife",
                "not knife",
                "knife",
                false
        );

        TruthBullet wrongBullet = new TruthBullet(wrongEvidence);

        assertFalse(debate.checkContradiction(wrongBullet));
        assertFalse(debate.isFinished());
    }

    @Test
    void correctTruthBulletOnWeakPointFinishesDebate() {
        NonStopDebate debate = new NonStopDebate("case1");

        NonStopDebateStatement weakPoint =
                new NonStopDebateStatement("Shuichi Saihara", "Test",
                        "knife", true);
        debate.addStatement(weakPoint);

        Evidence correctEvidence = new Evidence(
                "knife",
                "knife",
                "there was a knife",
                false
        );

        TruthBullet correctBullet = new TruthBullet(correctEvidence);

        assertTrue(debate.checkContradiction(correctBullet));
        assertTrue(debate.isFinished());
    }

    @Test
    void correctEvidenceOnNonWeakPointDoesNotFinishDebate() {
        NonStopDebate debate = new NonStopDebate("case1");

        NonStopDebateStatement notweakPoint =
                new NonStopDebateStatement("Shuichi Saihara", "Test",
                        "null", false);
        debate.addStatement(notweakPoint);

        Evidence evidence = new Evidence(
                "knife",
                "knife",
                "there was a knife",
                false
        );

        TruthBullet bullet = new TruthBullet(evidence);

        assertFalse(debate.checkContradiction(bullet));
        assertFalse(debate.isFinished());
    }

    @Test
    void resetRestartsDebateAfterItWasSolved() {
        NonStopDebate debate = new NonStopDebate("case1");

        NonStopDebateStatement first =
                new NonStopDebateStatement("A", "First", null, false);

        NonStopDebateStatement weakPoint =
                new NonStopDebateStatement("B", "Contradiction", "knife", true);

        debate.addStatement(first);
        debate.addStatement(weakPoint);

        debate.nextStatement();

        Evidence evidence = new Evidence("knife", "Knife", "Weapon.", false);
        TruthBullet bullet = new TruthBullet(evidence);

        assertTrue(debate.checkContradiction(bullet));
        assertTrue(debate.isFinished());

        debate.reset();

        assertFalse(debate.isFinished());
        assertSame(first, debate.getCurrentStatement());
    }

}