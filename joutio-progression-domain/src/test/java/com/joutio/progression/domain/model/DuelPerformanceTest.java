package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuelPerformanceTest {

    @Test
    void xp_isTheScorePlusTheVictoryBonus() {
        assertEquals(new Xp(100), performance(100, DuelOutcome.LOSS).xp());
        assertEquals(new Xp(100), performance(100, DuelOutcome.DRAW).xp());
        assertEquals(new Xp(150), performance(100, DuelOutcome.WIN).xp());
        assertEquals(new Xp(50), performance(100, DuelOutcome.WIN).victoryBonus());
        assertEquals(Xp.none(), performance(100, DuelOutcome.LOSS).victoryBonus());
    }

    @Test
    void valuesAreNeverNegative() {
        assertThrows(ProgressionProblems.NegativeGameScoreProblem.class, () -> new GameScore(-1));
        assertThrows(ProgressionProblems.NegativeXpProblem.class, () -> new Xp(-1));
        assertThrows(ProgressionProblems.NegativeAnswerCountProblem.class, () -> new AnswerCount(-1));
    }

    @Test
    void aPerfectScoreIsTheMaximum() {
        assertTrue(new GameScore(GameScore.PERFECT).perfect());
        assertTrue(!new GameScore(GameScore.PERFECT - 1).perfect());
    }

    private static DuelPerformance performance(int score, DuelOutcome outcome) {
        return new DuelPerformance(new GameScore(score), outcome, AnswerCount.none(), AnswerCount.none());
    }
}
