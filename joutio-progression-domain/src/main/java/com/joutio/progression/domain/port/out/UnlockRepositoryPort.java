package com.joutio.progression.domain.port.out;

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

    void delete(PlayerIdentifier playerId);

    /** Vide le read model (rejeu). */
    void deleteAll();
}
