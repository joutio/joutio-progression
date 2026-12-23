package com.joutio.progression.application.port.out;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.GameXp;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.Optional;

/** Read model des récompenses de partie. */
@SecondaryPort
public interface GameRewardRepositoryPort {

    void save(GameReward reward);

    Optional<GameReward> find(PlayerIdentifier playerId, GameIdentifier gameId);

    List<GameXp> findGameXp(PlayerIdentifier playerId, List<GameIdentifier> gameIds);

    void delete(PlayerIdentifier playerId);

    void deleteAll();
}
