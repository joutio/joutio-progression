package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;
import java.time.LocalDate;
import java.util.List;

/** Activité d'un joueur ({@code GetActivityQuery}) : série courante et record, détail des jours joués. */
@QueryModel
public record Activity(
        PlayerIdentifier playerId,
        int currentStreak,
        int longestStreak,
        @Nullable LocalDate lastActiveDate,
        int totalActiveDays,
        List<ActivityDay> days
) {
}
