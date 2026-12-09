package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.Badge;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;
import java.time.Instant;

/** Badge obtenu par un joueur ; {@code gameId} est la partie qui l'a débloqué, {@code null} hors duel. */
@QueryModel
public record BadgeUnlock(PlayerIdentifier playerId, Badge badge, Instant earnedAt, @Nullable GameIdentifier gameId) {
}
