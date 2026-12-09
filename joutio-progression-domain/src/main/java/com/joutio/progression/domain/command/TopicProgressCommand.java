package com.joutio.progression.domain.command;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.identifier.TopicProgressIdentifier;
import com.joutio.progression.domain.model.DuelPerformance;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;
import java.time.Instant;

/** La progression d'un joueur dans un sujet. */
public sealed interface TopicProgressCommand {

    /** Attribue l'XP d'un duel entre humains terminé dans le sujet, une fois par partie. */
    @Command
    record AwardTopicXpCommand(
            @TargetAggregateIdentifier TopicProgressIdentifier topicProgressId,
            PlayerIdentifier playerId,
            TopicIdentifier topicId,
            GameIdentifier gameId,
            DuelPerformance performance,
            Instant endedAt
    ) implements TopicProgressCommand {

        public static AwardTopicXpCommand of(PlayerIdentifier playerId,
                                             TopicIdentifier topicId,
                                             GameIdentifier gameId,
                                             DuelPerformance performance,
                                             Instant endedAt) {
            return new AwardTopicXpCommand(
                    TopicProgressIdentifier.of(playerId, topicId),
                    playerId,
                    topicId,
                    gameId,
                    performance,
                    endedAt);
        }
    }
}
