package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.ValueObject;

/**
 * Ce qu'un joueur a fait dans un duel entre humains : son score, son issue, ses réponses rapides et ses bonnes réponses
 * sur une question illustrée. L'XP qu'il en tire : le score, plus {@link ProgressionRules#WIN_BONUS} s'il gagne.
 */
public record DuelPerformance(
        GameScore score,
        DuelOutcome outcome,
        AnswerCount fastAnswers,
        AnswerCount imageCorrectAnswers
) implements ValueObject {

    public Xp xp() {
        return new Xp(score.value()).plus(victoryBonus());
    }

    /** La part de l'XP due à la victoire. */
    public Xp victoryBonus() {
        if (outcome.won()) {
            return new Xp(ProgressionRules.WIN_BONUS);
        }
        return Xp.none();
    }
}
