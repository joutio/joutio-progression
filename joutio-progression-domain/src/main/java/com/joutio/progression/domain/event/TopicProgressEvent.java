package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.TopicProgress;

import java.time.Instant;

/** La progression d'un joueur dans un sujet. */
public interface TopicProgressEvent {

    String userId();

    String topicId();

    /**
     * Une partie terminée dans le sujet : l'XP qu'elle rapporte ({@code gameXp}, 0 pour un entraînement) et la
     * progression entière dans le sujet après elle ({@code progress} : XP et parties humaines).
     */
    record TopicProgressChangedEvent(String userId, String topicId, String gameId, int gameXp, int gameScore,
                                     boolean won, boolean botGame, TopicProgress progress, Instant changedAt)
            implements TopicProgressEvent {
    }

    /** Un palier de maîtrise franchi, au-delà du Fer ; un duel qui en saute plusieurs les annonce tous, dans l'ordre. */
    record MasteryTierReachedEvent(String userId, String topicId, MasteryTier tier, Instant reachedAt)
            implements TopicProgressEvent {
    }
}
