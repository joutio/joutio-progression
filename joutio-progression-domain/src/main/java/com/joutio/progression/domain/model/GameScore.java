package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.jmolecules.ddd.types.ValueObject;

/** Le score d'un joueur à la fin d'une partie. Jamais négatif. */
public record GameScore(int value) implements ValueObject, Comparable<GameScore> {

    /** Score maximal d'un duel : 6 questions normales et la question bonus. */
    public static final int PERFECT = 160;

    public GameScore {
        if (value < 0) {
            throw new ProgressionProblems.NegativeGameScoreProblem(value);
        }
    }

    public static GameScore none() {
        return new GameScore(0);
    }

    /** Le score maximal est atteint. */
    public boolean perfect() {
        return value >= PERFECT;
    }

    public GameScore best(GameScore other) {
        if (other.value > value) {
            return other;
        }
        return this;
    }

    @Override
    public int compareTo(GameScore other) {
        return Integer.compare(value, other.value);
    }
}
