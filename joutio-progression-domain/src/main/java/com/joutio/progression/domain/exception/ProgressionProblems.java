package com.joutio.progression.domain.exception;

import com.joutio.microservice.core.domain.exception.BaseProblem;
import com.joutio.microservice.core.domain.exception.ProblemCategory;
import java.util.Map;

/** Les problèmes de valeur de la progression : aucun ne porte l'identifiant d'un agrégat. */
public final class ProgressionProblems {

    private ProgressionProblems() {
    }

    public static class NegativeXpProblem extends BaseProblem {
        public NegativeXpProblem(int value) {
            super(
                    "urn:joutio:progression:negativeXp",
                    ProblemCategory.VALIDATION,
                    "XP cannot be negative",
                    "An amount of XP is zero or more",
                    Map.of("value", value));
        }
    }

    public static class NegativeGameScoreProblem extends BaseProblem {
        public NegativeGameScoreProblem(int value) {
            super(
                    "urn:joutio:progression:negativeGameScore",
                    ProblemCategory.VALIDATION,
                    "A game score cannot be negative",
                    "A game score is zero or more",
                    Map.of("value", value));
        }
    }

    public static class NegativeEloRatingProblem extends BaseProblem {
        public NegativeEloRatingProblem(int value) {
            super(
                    "urn:joutio:progression:negativeEloRating",
                    ProblemCategory.VALIDATION,
                    "An Elo rating cannot be negative",
                    "An Elo rating is zero or more",
                    Map.of("value", value));
        }
    }

    public static class NegativeAnswerCountProblem extends BaseProblem {
        public NegativeAnswerCountProblem(int value) {
            super(
                    "urn:joutio:progression:negativeAnswerCount",
                    ProblemCategory.VALIDATION,
                    "An answer count cannot be negative",
                    "An answer count is zero or more",
                    Map.of("value", value));
        }
    }
}
