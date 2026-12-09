package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import org.jmolecules.architecture.cqrs.QueryModel;
import java.time.Instant;

/**
 * Titre thématique débloqué : palier de maîtrise atteint dans un sujet, daté. Le Fer est obtenu à la première partie
 * humaine terminée dans le sujet, les paliers suivants à leur seuil d'XP ({@link MasteryTier}).
 */
@QueryModel
public record TitleUnlock(PlayerIdentifier playerId, TopicIdentifier topicId, MasteryTier tier, Instant unlockedAt) {
}
