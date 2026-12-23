package com.joutio.progression.application.port.out;

import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.BadgeUnlock;
import com.joutio.progression.domain.query.PlayerUnlocks;
import com.joutio.progression.domain.query.TitleUnlock;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/** Read model des déblocages datés : un déblocage déjà connu garde sa date la plus ancienne. */
@SecondaryPort
public interface UnlockRepositoryPort {

    void saveTitle(TitleUnlock unlock);

    void saveBadge(BadgeUnlock unlock);

    PlayerUnlocks findByPlayerId(PlayerIdentifier playerId);

    /** Les titres du joueur, filtrés, triés et paginés par {@code request} ; plus récents d'abord par défaut. */
    SearchResponse<TitleUnlock> searchTitles(PlayerIdentifier playerId, SearchRequest request);

    void delete(PlayerIdentifier playerId);

    /** Vide le read model (rejeu). */
    void deleteAll();
}
