package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.jmolecules.ddd.types.ValueObject;

/** L'Elo d'un joueur en duel, tous sujets confondus ({@link EloRules}). Jamais négatif. */
public record EloRating(int value) implements ValueObject, Comparable<EloRating> {

    public EloRating {
        if (value < 0) {
            throw new ProgressionProblems.NegativeEloRatingProblem(value);
        }
    }

    public static EloRating initial() {
        return new EloRating(EloRules.INITIAL_RATING);
    }

    /** La variation d'Elo d'un duel contre {@code opponent}, arrondie ; l'Elo ne descend pas sous zéro. */
    public EloChange changeAgainst(EloRating opponent, DuelOutcome outcome) {
        double expected = 1.0 / (1.0 + Math.pow(10.0, (opponent.value - value) / 400.0));
        long next = Math.round(value + EloRules.K_FACTOR * (outcome.eloScore() - expected));
        int floored = (int) Math.max(0, next);
        return new EloChange(floored - value);
    }

    public EloRating plus(EloChange change) {
        return new EloRating(value + change.value());
    }

    public EloRating best(EloRating other) {
        if (other.value > value) {
            return other;
        }
        return this;
    }

    @Override
    public int compareTo(EloRating other) {
        return Integer.compare(value, other.value);
    }
}
