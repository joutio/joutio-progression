package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.Xp;
import org.jmolecules.architecture.cqrs.QueryModel;

/** L'XP et la variation d'Elo d'un joueur pour un duel (historique). */
@QueryModel
public record GameXp(GameIdentifier gameId, Xp xp, EloChange ratingChange, boolean rated) {
}
