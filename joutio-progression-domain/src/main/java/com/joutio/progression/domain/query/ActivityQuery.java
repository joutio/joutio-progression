package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import java.time.LocalDate;

/** Lecture de l'activité journalière d'un joueur. */
public interface ActivityQuery {

    /** Activité sur la fenêtre inclusive {@code [from, to]}. */
    record GetActivityQuery(PlayerIdentifier playerId, LocalDate from, LocalDate to) implements ActivityQuery {
    }

    /**
     * Veille de l'activité du joueur : aucune valeur initiale ({@code null}), puis le jour joué à chaque partie comptée
     * ({@link ActivityDay}, parties du jour à jour).
     */
    record WatchActivityQuery(PlayerIdentifier playerId) implements ActivityQuery {
    }
}
