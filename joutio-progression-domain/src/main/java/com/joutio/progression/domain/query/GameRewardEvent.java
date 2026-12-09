package com.joutio.progression.domain.query;

/** Événements de lecture de la récompense d'un duel (ressource {@code game-reward}), émis par sa projection. */
public sealed interface GameRewardEvent {

    /** La récompense après le changement. */
    record GameRewardUpdatedEvent(GameReward reward) implements GameRewardEvent {
    }
}
