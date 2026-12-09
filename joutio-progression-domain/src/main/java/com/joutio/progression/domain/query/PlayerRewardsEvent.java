package com.joutio.progression.domain.query;

/** Événements de lecture des récompenses (ressource {@code rewards}), émis par leur projection. */
public sealed interface PlayerRewardsEvent {

    /** Les récompenses après le changement. */
    record PlayerRewardsUpdatedEvent(PlayerRewards rewards) implements PlayerRewardsEvent {
    }
}
