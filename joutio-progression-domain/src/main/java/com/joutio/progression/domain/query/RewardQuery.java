package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;

/** Lectures des récompenses. */
public interface RewardQuery {

    /** Les récompenses débloquées ({@link PlayerRewards}), puis sa valeur à chaque changement. */
    record GetRewardsQuery(PlayerIdentifier playerId) implements RewardQuery {
    }
}
