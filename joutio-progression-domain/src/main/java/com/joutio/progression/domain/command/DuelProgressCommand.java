package com.joutio.progression.domain.command;

import com.joutio.progression.domain.model.DuelOutcome;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

/** La progression d'un joueur en duel contre des humains, identifiée par {@code duel-progress:<userId>}. */
public interface DuelProgressCommand {

    static String duelProgressId(String userId) {
        return "duel-progress:" + userId;
    }

    /**
     * Compte un duel humain terminé, une fois par partie. {@code opponentRating} est l'Elo de l'adversaire avant le
     * duel, préparé par l'appelant ; {@code day} est le jour local du duel, pour le plafond anti-farm.
     */
    record RecordDuelCommand(@TargetAggregateIdentifier String duelProgressId, String userId, String gameId,
                             String opponentId, int opponentRating, DuelOutcome outcome, int gameScore, LocalDate day)
            implements DuelProgressCommand {

        public static RecordDuelCommand of(String userId, String gameId, String opponentId, int opponentRating,
                                           DuelOutcome outcome, int gameScore, LocalDate day) {
            return new RecordDuelCommand(DuelProgressCommand.duelProgressId(userId), userId, gameId, opponentId,
                    opponentRating, outcome, gameScore, day);
        }
    }
}
