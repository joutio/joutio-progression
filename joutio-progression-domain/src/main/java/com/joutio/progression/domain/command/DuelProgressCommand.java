package com.joutio.progression.domain.command;

import com.joutio.progression.domain.identifier.DuelProgressIdentifier;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloRating;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;
import java.time.Instant;
import java.time.LocalDate;

/** La progression d'un joueur en duel contre des humains. */
public sealed interface DuelProgressCommand {

    /**
     * Compte un duel entre humains terminé, une fois par partie. {@code opponentRating} est l'Elo de l'adversaire avant
     * le duel et {@code day} le jour local du duel (plafond anti-farm), préparés par l'appelant.
     */
    @Command
    record RecordDuelCommand(
            @TargetAggregateIdentifier DuelProgressIdentifier duelProgressId,
            PlayerIdentifier playerId,
            GameIdentifier gameId,
            PlayerIdentifier opponentId,
            EloRating opponentRating,
            DuelPerformance performance,
            LocalDate day,
            Instant endedAt
    ) implements DuelProgressCommand {

        public static RecordDuelCommand of(PlayerIdentifier playerId,
                                           GameIdentifier gameId,
                                           PlayerIdentifier opponentId,
                                           EloRating opponentRating,
                                           DuelPerformance performance,
                                           LocalDate day,
                                           Instant endedAt) {
            return new RecordDuelCommand(
                    DuelProgressIdentifier.of(playerId),
                    playerId,
                    gameId,
                    opponentId,
                    opponentRating,
                    performance,
                    day,
                    endedAt);
        }
    }
}
