package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.GameReward;

import java.time.Instant;

/**
 * Ce qu'une partie a rapporté à un joueur. Chaque événement porte la récompense entière après lui ({@code reward}, à
 * sa version) : le client l'applique telle quelle à la ressource {@code game-reward}.
 */
public sealed interface GameRewardEvent {

    String userId();

    String gameId();

    GameReward reward();

    /** Ce qui a changé la récompense : l'XP de la partie, le duel compté, ou un badge débloqué. */
    enum Source { XP, DUEL, BADGE }

    record GameRewardChangedEvent(String userId, String gameId, Source source, GameReward reward, Instant changedAt)
            implements GameRewardEvent {
    }
}
