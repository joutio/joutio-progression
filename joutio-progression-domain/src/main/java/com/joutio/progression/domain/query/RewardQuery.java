package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;

/** Lectures des récompenses. */
public interface RewardQuery {

    /** Les récompenses débloquées ({@link PlayerRewards}), puis chaque {@code PlayerRewardsUpdatedEvent}. */
    record GetRewardsQuery(PlayerIdentifier playerId) implements RewardQuery {
    }
}
