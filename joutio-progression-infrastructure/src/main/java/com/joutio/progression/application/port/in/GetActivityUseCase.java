package com.joutio.progression.application.port.in;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.Activity;
import org.jmolecules.architecture.hexagonal.PrimaryPort;

import java.time.LocalDate;

/** Lecture de l'activité journalière d'un joueur. */
@PrimaryPort
public interface GetActivityUseCase {

    /** Activité sur la fenêtre inclusive {@code [from, to]} ; un joueur sans partie a une activité neutre. */
    Activity get(PlayerIdentifier playerId, LocalDate from, LocalDate to);
}
