package com.joutio.progression.domain.model;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import org.jmolecules.ddd.types.ValueObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Les duels classés par adversaire et par jour local, pour le plafond anti-farm ({@link EloRules#DAILY_OPPONENT_CAP}). */
public record DailyRatedDuels(Map<OpponentDay, Integer> countByOpponentDay) implements ValueObject {

    /** Un adversaire un jour donné. */
    public record OpponentDay(PlayerIdentifier opponentId, LocalDate day) implements ValueObject {
    }

    public DailyRatedDuels {
        countByOpponentDay = Map.copyOf(countByOpponentDay);
    }

    public static DailyRatedDuels none() {
        return new DailyRatedDuels(Map.of());
    }

    /** Le plafond est atteint : un nouveau duel contre cet adversaire ce jour-là ne serait pas classé. */
    public boolean capReached(PlayerIdentifier opponentId, LocalDate day) {
        int rated = countByOpponentDay.getOrDefault(new OpponentDay(opponentId, day), 0);
        return rated >= EloRules.DAILY_OPPONENT_CAP;
    }

    public DailyRatedDuels with(PlayerIdentifier opponentId, LocalDate day) {
        Map<OpponentDay, Integer> updated = new HashMap<>(countByOpponentDay);
        updated.merge(new OpponentDay(opponentId, day), 1, Integer::sum);
        return new DailyRatedDuels(updated);
    }
}
