package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import java.time.LocalDate;

/** Lecture de l'activité journalière d'un joueur. */
public interface ActivityQuery {

    /** Activité sur la fenêtre inclusive {@code [from, to]}. */
    record GetActivityQuery(PlayerIdentifier playerId, LocalDate from, LocalDate to) implements ActivityQuery {
    }
}
