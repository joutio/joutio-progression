package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.Badge;
import org.jspecify.annotations.Nullable;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

/** La forme stockée des compteurs et badges : le schéma ne dépend pas du domaine. */
public record BadgeProgressJson(
        int humanDuels,
        int humanWins,
        int currentWinStreak,
        int bestWinStreak,
        int perfectDuels,
        int fastAnswers,
        int imageCorrectAnswers,
        Map<String, Integer> xpByTopic,
        int currentDayStreak,
        int longestDayStreak,
        @Nullable LocalDate lastActiveDay,
        int followersGained,
        int challengesSent,
        Set<Badge> badges,
        long version
) {
}
