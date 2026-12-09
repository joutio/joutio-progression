package com.joutio.progression.domain.model;

import com.joutio.progression.domain.exception.ProgressionProblems;
import org.jmolecules.ddd.types.ValueObject;

/** Un nombre de réponses (rapides, justes sur une question illustrée). Jamais négatif. */
public record AnswerCount(int value) implements ValueObject {

    public AnswerCount {
        if (value < 0) {
            throw new ProgressionProblems.NegativeAnswerCountProblem(value);
        }
    }

    public static AnswerCount none() {
        return new AnswerCount(0);
    }

    public AnswerCount plus(AnswerCount other) {
        return new AnswerCount(value + other.value);
    }
}
