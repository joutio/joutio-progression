package com.joutio.progression.domain.query;

/** Lectures des récompenses. */
public interface RewardQuery {

    /**
     * Les récompenses débloquées du joueur ({@link com.joutio.progression.domain.model.PlayerRewards}, vides à la
     * version -1 avant toute récompense), puis chaque {@code RewardProgressEvent}. Lue aussi pour préparer une
     * commande (styles d'avatar débloqués).
     */
    record GetRewardsQuery(String userId) implements RewardQuery {
    }
}
