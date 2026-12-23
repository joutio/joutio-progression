package com.joutio.progression.domain.model;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DayStreakTest {

    private static final LocalDate DAY = LocalDate.of(2026, 9, 18);

    @Test
    void consecutiveDaysExtendTheStreak_andTheSameDayCountsOnce() {
        DayStreak streak = DayStreak.none().after(DAY).after(DAY).after(DAY.plusDays(1));

        assertEquals(new DayStreak(2, 2, DAY.plusDays(1)), streak);
    }

    @Test
    void aGapRestartsTheStreak_butKeepsTheLongest() {
        DayStreak streak = DayStreak.none().after(DAY).after(DAY.plusDays(1)).after(DAY.plusDays(4));

        assertEquals(new DayStreak(1, 2, DAY.plusDays(4)), streak);
    }

    @Test
    void theStreakIsAliveTodayAndTheDayAfterOnly() {
        DayStreak streak = DayStreak.none().after(DAY);

        assertEquals(1, streak.currentAt(DAY.plusDays(1)));
        assertEquals(0, streak.currentAt(DAY.plusDays(2)));
        assertEquals(0, DayStreak.none().currentAt(DAY));
    }

    @Test
    void aDayNotYetCounted_opensADayOfTheStreak() {
        DayStreak streak = DayStreak.none().after(DAY);

        assertEquals(true, streak.opens(DAY.plusDays(1)));
        assertEquals(false, streak.opens(DAY));
    }
}
