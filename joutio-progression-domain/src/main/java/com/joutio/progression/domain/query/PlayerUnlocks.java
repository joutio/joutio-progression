package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;
import java.util.List;

/** Déblocages datés d'un joueur : titres thématiques (plus récents d'abord) et badges. */
@QueryModel
public record PlayerUnlocks(PlayerIdentifier playerId, List<TitleUnlock> titles, List<BadgeUnlock> badges) {

    public PlayerUnlocks {
        titles = List.copyOf(titles);
        badges = List.copyOf(badges);
    }
}
