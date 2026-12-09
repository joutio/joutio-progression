package com.joutio.progression.domain.model;

import com.joutio.progression.domain.identifier.TopicIdentifier;
import org.jmolecules.ddd.types.ValueObject;
import java.util.HashMap;
import java.util.Map;

/** L'XP des duels d'un joueur, sujet par sujet. */
public record TopicXpTally(Map<TopicIdentifier, Xp> xpByTopic) implements ValueObject {

    public TopicXpTally {
        xpByTopic = Map.copyOf(xpByTopic);
    }

    public static TopicXpTally none() {
        return new TopicXpTally(Map.of());
    }

    public TopicXpTally with(TopicIdentifier topicId, Xp xp) {
        Map<TopicIdentifier, Xp> updated = new HashMap<>(xpByTopic);
        updated.merge(topicId, xp, Xp::plus);
        return new TopicXpTally(updated);
    }

    public Xp of(TopicIdentifier topicId) {
        return xpByTopic.getOrDefault(topicId, Xp.none());
    }

    /** L'XP du sujet le mieux joué. */
    public Xp highest() {
        Xp highest = Xp.none();
        for (Xp xp : xpByTopic.values()) {
            if (xp.compareTo(highest) > 0) {
                highest = xp;
            }
        }
        return highest;
    }

    /** Les sujets où le joueur a gagné de l'XP. */
    public int playedTopics() {
        int played = 0;
        for (Xp xp : xpByTopic.values()) {
            if (xp.value() > 0) {
                played++;
            }
        }
        return played;
    }
}
