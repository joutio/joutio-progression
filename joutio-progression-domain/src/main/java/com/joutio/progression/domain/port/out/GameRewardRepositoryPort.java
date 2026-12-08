package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;

import java.util.List;
import java.util.Optional;

/** Port sortant - read model des récompenses de partie ({@code game_reward}). */
public interface GameRewardRepositoryPort {

    void save(GameReward reward);

    Optional<GameReward> find(String userId, String gameId);

    List<GameXp> findGameXp(String userId, List<String> gameIds);
}
