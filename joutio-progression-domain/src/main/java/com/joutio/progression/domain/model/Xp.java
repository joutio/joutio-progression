package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.jmolecules.ddd.types.ValueObject;

/** Une quantité d'XP : gagnée dans une partie, ou cumulée dans un sujet. Jamais négative. */
public record Xp(int value) implements ValueObject, Comparable<Xp> {

    public Xp {
        if (value < 0) {
            throw new ProgressionProblems.NegativeXpProblem(value);
        }
    }

    public static Xp none() {
        return new Xp(0);
    }

    public Xp plus(Xp other) {
        return new Xp(value + other.value);
    }

    public boolean reaches(int threshold) {
        return value >= threshold;
    }

    @Override
    public int compareTo(Xp other) {
        return Integer.compare(value, other.value);
    }
}
