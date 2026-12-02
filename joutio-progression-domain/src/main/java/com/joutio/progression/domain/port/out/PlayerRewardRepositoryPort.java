package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardGrant;
import com.joutio.progression.domain.model.RewardSource;

import java.time.Instant;
import java.util.List;

/** Persistance de la projection des récompenses. */
public interface PlayerRewardRepositoryPort {

    void grant(String userId, RewardCode code, RewardSource source, Instant unlockedAt);

    List<RewardGrant> findRewards(String userId);
}
