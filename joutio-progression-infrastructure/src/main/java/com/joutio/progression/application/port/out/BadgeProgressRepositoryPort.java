package com.joutio.progression.application.port.out;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.BadgeProgress;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;

/** Read model des compteurs et badges. */
@SecondaryPort
public interface BadgeProgressRepositoryPort {

    void save(BadgeProgress progress);

    Optional<BadgeProgress> find(PlayerIdentifier playerId);

    void delete(PlayerIdentifier playerId);
}
