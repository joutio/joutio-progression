package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;

import java.time.Instant;
import java.util.Optional;

/** Port sortant - read model des récompenses ({@code player_reward}), une ligne par récompense. */
public interface PlayerRewardRepositoryPort {

    /** Enregistre une récompense (idempotent) à la séquence de son événement. */
    void grant(String userId, RewardCode code, RewardSource source, Instant unlockedAt, long version);

    /** Les récompenses du joueur, à la version de la plus récente ; vide s'il n'en a aucune. */
    Optional<PlayerRewards> find(String userId);
}
