package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.TopicProgress;

import java.time.Instant;

/**
 * La progression d'un joueur dans un sujet. Chaque événement porte la progression entière après lui
 * ({@code progress}, à sa version) : le client l'applique telle quelle à la ressource {@code topic-progress}.
 */
public sealed interface TopicProgressEvent {

    String userId();

    String topicId();

    /** La progression après l'événement. */
    TopicProgress progress();

    /**
     * Une partie terminée dans le sujet : l'XP qu'elle rapporte ({@code gameXp}, 0 pour un entraînement) et la
     * progression entière dans le sujet après elle.
     */
    record TopicProgressChangedEvent(String userId, String topicId, String gameId, int gameXp, int gameScore,
                                     boolean won, boolean botGame, TopicProgress progress, Instant changedAt)
            implements TopicProgressEvent {
    }

    /**
     * Un palier de maîtrise franchi, au-delà du Fer ; un duel qui en saute plusieurs les annonce tous, dans l'ordre,
     * chacun avec la progression à sa propre version.
     */
    record MasteryTierReachedEvent(String userId, String topicId, MasteryTier tier, Instant reachedAt,
                                   TopicProgress progress) implements TopicProgressEvent {
    }
}
