package com.joutio.progression.domain.event;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.DuelPerformance;
import org.jmolecules.event.types.DomainEvent;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.time.LocalDate;

/** Les badges d'un joueur : les faits comptés, puis les badges qu'ils font acquérir. */
public sealed interface BadgeProgressEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /** Un duel entre humains compté, joué le jour local {@code day}. */
    record DuelCountedEvent(
            PlayerIdentifier playerId,
            GameIdentifier gameId,
            TopicIdentifier topicId,
            DuelPerformance performance,
            LocalDate day,
            Instant countedAt
    ) implements BadgeProgressEvent {
    }

    /** Un abonné gagné compté. */
    record FollowerCountedEvent(
            PlayerIdentifier playerId,
            PlayerIdentifier followerId,
            Instant countedAt
    ) implements BadgeProgressEvent {
    }

    /** Un défi abouti compté. */
    record ChallengeCountedEvent(
            PlayerIdentifier playerId,
            RoomIdentifier roomId,
            Instant countedAt
    ) implements BadgeProgressEvent {
    }

    /** Un badge acquis ; {@code gameId} est la partie qui l'a débloqué, {@code null} hors duel. */
    record BadgeEarnedEvent(
            PlayerIdentifier playerId,
            Badge badge,
            @Nullable GameIdentifier gameId,
            Instant earnedAt
    ) implements BadgeProgressEvent {
    }
}
