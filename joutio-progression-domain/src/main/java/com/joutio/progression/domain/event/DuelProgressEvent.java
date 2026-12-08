package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.DuelProgress;

import java.time.Instant;
import java.time.LocalDate;

/**
 * La progression d'un joueur en duel contre des humains. Chaque événement porte la progression entière après lui
 * ({@code progress}, à sa version) : le client l'applique telle quelle à la ressource {@code duel-progress}.
 */
public sealed interface DuelProgressEvent {

    String userId();

    DuelProgress progress();

    /**
     * Un duel humain compté : la progression entière après lui, la variation d'Elo et si le duel a été classé (hors
     * plafond anti-farm de la paire pour ce jour).
     */
    record DuelProgressChangedEvent(String userId, String gameId, String opponentId, LocalDate day,
                                    DuelProgress progress, int ratingDelta, boolean rated, Instant changedAt)
            implements DuelProgressEvent {
    }
}
