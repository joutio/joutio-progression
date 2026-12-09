package com.joutio.progression.domain.query;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.RewardCode;
import org.jmolecules.architecture.cqrs.QueryModel;
import java.time.Instant;

/** Une récompense débloquée par un joueur, avec le badge qui l'a débloquée et sa date. */
@QueryModel
public record RewardGrant(RewardCode code, Badge badge, Instant unlockedAt) {
}
