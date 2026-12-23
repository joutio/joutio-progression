package com.joutio.progression.application.port.out;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.PlayerRewards;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;

/** Read model des récompenses tirées des badges, une ligne par récompense. */
@SecondaryPort
public interface PlayerRewardRepositoryPort {

    void save(PlayerRewards rewards);

    Optional<PlayerRewards> find(PlayerIdentifier playerId);

    void delete(PlayerIdentifier playerId);

    /** Vide le read model (rejeu). */
    void deleteAll();
}
