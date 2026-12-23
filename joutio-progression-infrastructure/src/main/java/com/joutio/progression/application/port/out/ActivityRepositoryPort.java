package com.joutio.progression.application.port.out;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.query.ActivityDay;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Activité journalière, tirée des fins de partie. */
@SecondaryPort
public interface ActivityRepositoryPort {

    Optional<DayStreak> findStreak(PlayerIdentifier playerId);

    void saveStreak(PlayerIdentifier playerId, DayStreak streak);

    /** Compte une partie pour un jour ; {@code false} si elle l'était déjà. */
    boolean countGame(PlayerIdentifier playerId, LocalDate day, GameIdentifier gameId);

    /** Jours joués sur une fenêtre inclusive. */
    List<ActivityDay> findDays(PlayerIdentifier playerId, LocalDate from, LocalDate to);

    void delete(PlayerIdentifier playerId);
}
