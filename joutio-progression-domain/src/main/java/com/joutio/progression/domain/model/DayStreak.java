package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.ValueObject;
import org.jspecify.annotations.Nullable;
import java.time.LocalDate;

/**
 * La série de jours joués : un jour actif la prolonge si le dernier jour actif est la veille, la relance à 1 sinon, et
 * ne change rien s'il est déjà compté.
 */
public record DayStreak(int currentStreak, int longestStreak, @Nullable LocalDate lastActiveDay) implements ValueObject {

    public static DayStreak none() {
        return new DayStreak(0, 0, null);
    }

    public DayStreak after(LocalDate day) {
        if (day.equals(lastActiveDay)) {
            return this;
        }
        boolean consecutive = lastActiveDay != null && lastActiveDay.plusDays(1).equals(day);
        int streak = 1;
        if (consecutive) {
            streak = currentStreak + 1;
        }
        return new DayStreak(streak, Math.max(longestStreak, streak), day);
    }

    /** Ce jour n'est-il pas encore compté : un duel joué ce jour-là ouvre-t-il un jour de la série ? */
    public boolean opens(LocalDate day) {
        return !day.equals(lastActiveDay);
    }

    /** La série encore vivante à {@code today} : zéro sans activité depuis avant-hier. */
    public int currentAt(LocalDate today) {
        if (lastActiveDay == null || lastActiveDay.isBefore(today.minusDays(1))) {
            return 0;
        }
        return currentStreak;
    }
}
