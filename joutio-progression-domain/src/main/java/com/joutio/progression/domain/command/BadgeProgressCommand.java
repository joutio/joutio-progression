package com.joutio.progression.domain.command;

import com.joutio.progression.domain.identifier.BadgeProgressIdentifier;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.DuelPerformance;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;
import java.time.Instant;
import java.time.LocalDate;

/** Les badges d'un joueur : chaque commande compte un fait, une fois, puis évalue les badges. */
public sealed interface BadgeProgressCommand {

    /** Compte un duel entre humains terminé, joué le jour local {@code day}, une fois par partie. */
    @Command
    record CountDuelCommand(
            @TargetAggregateIdentifier BadgeProgressIdentifier badgeProgressId,
            PlayerIdentifier playerId,
            GameIdentifier gameId,
            TopicIdentifier topicId,
            DuelPerformance performance,
            LocalDate day,
            Instant endedAt
    ) implements BadgeProgressCommand {

        public static CountDuelCommand of(PlayerIdentifier playerId,
                                          GameIdentifier gameId,
                                          TopicIdentifier topicId,
                                          DuelPerformance performance,
                                          LocalDate day,
                                          Instant endedAt) {
            return new CountDuelCommand(
                    BadgeProgressIdentifier.of(playerId),
                    playerId,
                    gameId,
                    topicId,
                    performance,
                    day,
                    endedAt);
        }
    }

    /** Compte un abonné gagné, une fois par suiveur (se désabonner ne retire rien). */
    @Command
    record CountFollowerCommand(
            @TargetAggregateIdentifier BadgeProgressIdentifier badgeProgressId,
            PlayerIdentifier playerId,
            PlayerIdentifier followerId,
            Instant followedAt
    ) implements BadgeProgressCommand {

        public static CountFollowerCommand of(PlayerIdentifier playerId,
                                              PlayerIdentifier followerId,
                                              Instant followedAt) {
            return new CountFollowerCommand(
                    BadgeProgressIdentifier.of(playerId),
                    playerId,
                    followerId,
                    followedAt);
        }
    }

    /** Compte un défi lancé par le joueur et abouti à une partie, une fois par salle. */
    @Command
    record CountChallengeCommand(
            @TargetAggregateIdentifier BadgeProgressIdentifier badgeProgressId,
            PlayerIdentifier playerId,
            RoomIdentifier roomId,
            Instant completedAt
    ) implements BadgeProgressCommand {

        public static CountChallengeCommand of(PlayerIdentifier playerId,
                                               RoomIdentifier roomId,
                                               Instant completedAt) {
            return new CountChallengeCommand(
                    BadgeProgressIdentifier.of(playerId),
                    playerId,
                    roomId,
                    completedAt);
        }
    }
}
