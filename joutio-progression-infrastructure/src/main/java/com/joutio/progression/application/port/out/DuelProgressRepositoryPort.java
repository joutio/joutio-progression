package com.joutio.progression.application.port.out;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.DuelProgress;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Read model de la progression en duel. */
@SecondaryPort
public interface DuelProgressRepositoryPort {

    void save(DuelProgress progress);

    Optional<DuelProgress> find(PlayerIdentifier playerId);

    /** Progression des joueurs connus ; un joueur sans duel humain est absent. */
    Map<PlayerIdentifier, DuelProgress> findAll(List<PlayerIdentifier> playerIds);

    void delete(PlayerIdentifier playerId);
}
