package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EloRatingTest {

    @Test
    void startsAtTheInitialRating() {
        assertEquals(new EloRating(200), EloRating.initial());
    }

    @Test
    void equalRatings_moveByHalfTheK() {
        EloRating rating = new EloRating(200);
        assertEquals(new EloChange(10), rating.changeAgainst(rating, DuelOutcome.WIN));
        assertEquals(new EloChange(-10), rating.changeAgainst(rating, DuelOutcome.LOSS));
        assertEquals(EloChange.none(), rating.changeAgainst(rating, DuelOutcome.DRAW));
    }

    @Test
    void upset_againstAStrongerPlayerPaysMore() {
        EloChange upset = new EloRating(200).changeAgainst(new EloRating(1000), DuelOutcome.WIN);
        EloChange expectedWin = new EloRating(1000).changeAgainst(new EloRating(200), DuelOutcome.WIN);
        assertTrue(upset.value() > expectedWin.value());
        assertTrue(upset.value() > 10);
    }

    @Test
    void neverGoesBelowZero() {
        EloRating rating = new EloRating(10);
        EloChange change = rating.changeAgainst(new EloRating(0), DuelOutcome.LOSS);
        assertEquals(new EloRating(0), rating.plus(change));
        assertThrows(ProgressionProblems.NegativeEloRatingProblem.class, () -> new EloRating(-1));
    }
}
