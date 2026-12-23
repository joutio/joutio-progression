package com.joutio.progression.domain.query;

import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.Xp;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * La progression d'un joueur dans un sujet ({@code GetTopicProgressQuery}), construite par la projection depuis ses
 * faits.
 *
 * @param xp      XP du joueur dans le sujet, d'où son palier de maîtrise ({@link #tier()})
 * @param games   duels entre humains joués dans le sujet
 * @param version séquence du dernier fait appliqué (-1 : sujet jamais joué)
 */
@QueryModel
public record TopicProgress(PlayerIdentifier playerId, TopicIdentifier topicId, Xp xp, int games, long version) {

    /** Le palier de maîtrise atteint dans le sujet. */
    public MasteryTier tier() {
        return MasteryTier.tierFor(xp);
    }

    public static TopicProgress initial(PlayerIdentifier playerId, TopicIdentifier topicId) {
        return new TopicProgress(playerId, topicId, Xp.none(), 0, -1);
    }

    public TopicProgress apply(TopicProgressEvent event, long sequence) {
        return switch (event) {
            case TopicProgressEvent.TopicXpAwardedEvent awarded ->
                    new TopicProgress(playerId, topicId, xp.plus(awarded.xp()), games + 1, sequence);
            case TopicProgressEvent.MasteryTierReachedEvent reached ->
                    new TopicProgress(playerId, topicId, xp, games, sequence);
        };
    }
}
