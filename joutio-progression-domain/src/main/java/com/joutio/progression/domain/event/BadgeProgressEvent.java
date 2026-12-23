package com.joutio.progression.domain.event;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.RewardCode;
import org.jmolecules.event.types.DomainEvent;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.time.LocalDate;

/** Les badges d'un joueur : les faits comptés, puis les badges qu'ils font acquérir. */
public sealed interface BadgeProgressEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /**
     * Un duel entre humains compté, joué le jour local {@code day}.
     *
     * @param openedStreakDay la série de jours joués atteinte quand ce duel ouvre son jour, {@code null} si le joueur
     *                        avait déjà joué ce jour-là
     */
    record DuelCountedEvent(
            PlayerIdentifier playerId,
            GameIdentifier gameId,
            TopicIdentifier topicId,
            DuelPerformance performance,
            LocalDate day,
            @Nullable Integer openedStreakDay,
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

    /**
     * Une récompense débloquée par un badge acquis ({@code RewardRules.forBadge}) : le fait que player recopie pour juger
     * un style d'avatar, sans connaître la règle badge → récompense.
     */
    record RewardUnlockedEvent(
            PlayerIdentifier playerId,
            RewardCode reward,
            Instant unlockedAt
    ) implements BadgeProgressEvent {
    }
}
