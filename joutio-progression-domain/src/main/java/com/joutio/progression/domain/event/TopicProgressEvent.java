package com.joutio.progression.domain.event;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.Xp;
import org.jmolecules.event.types.DomainEvent;
import java.time.Instant;

/** La progression d'un joueur dans un sujet. */
public sealed interface TopicProgressEvent extends DomainEvent {

    PlayerIdentifier playerId();

    TopicIdentifier topicId();

    /** Un duel entre humains terminé dans le sujet : l'XP qu'il rapporte, dont {@code victoryBonus} pour la victoire. */
    record TopicXpAwardedEvent(
            PlayerIdentifier playerId,
            TopicIdentifier topicId,
            GameIdentifier gameId,
            Xp xp,
            Xp victoryBonus,
            Instant awardedAt
    ) implements TopicProgressEvent {
    }

    /**
     * Un palier de maîtrise atteint par le duel {@code gameId} : le Fer au premier duel du sujet, puis chaque palier
     * franchi ; un duel qui en atteint plusieurs les annonce tous, dans l'ordre.
     */
    record MasteryTierReachedEvent(
            PlayerIdentifier playerId,
            TopicIdentifier topicId,
            GameIdentifier gameId,
            MasteryTier tier,
            Instant reachedAt
    ) implements TopicProgressEvent {
    }
}
