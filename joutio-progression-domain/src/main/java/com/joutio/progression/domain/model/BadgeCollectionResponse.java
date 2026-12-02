package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Collection de badges d'un joueur ({@link com.joutio.progression.domain.query.ProgressionQuery.GetBadgeCollectionQuery}) :
 * tout le catalogue, paliers verrouillés compris, groupé par famille, avec la progression de chaque compteur et la date
 * d'obtention des badges acquis.
 *
 * @param earnedCount badges acquis
 * @param totalCount  taille du catalogue
 */
public record BadgeCollectionResponse(int earnedCount, int totalCount, List<FamilyResponse> families) {

    public record FamilyResponse(String family, List<BadgeItemResponse> badges) {
    }

    /**
     * @param metric   compteur mesuré ({@link BadgeMetric})
     * @param progress valeur courante du compteur, plafonnée à {@code target} ({@code target} si acquis)
     * @param earnedAt date d'obtention, {@code null} si le badge n'est pas acquis
     */
    public record BadgeItemResponse(
            String code,
            String label,
            String tier,
            String metric,
            int target,
            boolean earned,
            int progress,
            @Nullable Instant earnedAt
    ) {
    }

    /** {@code today} : jour local du joueur, pour la série d'assiduité <b>courante</b> (0 après un jour manqué). */
    public static BadgeCollectionResponse of(BadgeProgress progress, List<BadgeUnlock> unlocks, LocalDate today) {
        Map<Badge, Instant> earnedAt = new EnumMap<>(Badge.class);
        unlocks.forEach(unlock -> earnedAt.put(unlock.badge(), unlock.earnedAt()));
        Set<Badge> earned = new HashSet<>(progress.badges());
        earned.addAll(earnedAt.keySet());
        List<FamilyResponse> families = Arrays.stream(BadgeFamily.values())
                .map(family -> new FamilyResponse(family.name(), Badge.ofFamily(family).stream()
                        .map(badge -> {
                            boolean acquired = earned.contains(badge);
                            int current = acquired && badge.isOneShot() ? badge.target()
                                    : metricValue(badge.metric(), progress, today);
                            return new BadgeItemResponse(badge.name(), badge.label(), badge.tier().name(),
                                    badge.metric().name(), badge.target(), acquired,
                                    Math.min(current, badge.target()), acquired ? earnedAt.get(badge) : null);
                        })
                        .toList()))
                .toList();
        return new BadgeCollectionResponse(earned.size(), Badge.values().length, families);
    }

    private static int metricValue(BadgeMetric metric, BadgeProgress progress, LocalDate today) {
        return switch (metric) {
            case HUMAN_DUELS -> progress.humanDuels();
            case HUMAN_WINS -> progress.humanWins();
            case TOPIC_MASTERY -> progress.xpByTopic().values().stream().mapToInt(Integer::intValue).max().orElse(0);
            case DISTINCT_TOPICS -> (int) progress.xpByTopic().values().stream().filter(xp -> xp > 0).count();
            case WIN_STREAK -> progress.bestWinStreak();
            case PERFECT_DUELS -> progress.perfectDuels();
            case FAST_ANSWERS -> progress.fastAnswersTotal();
            case DAILY_STREAK -> progress.lastActiveDay() == null
                    || progress.lastActiveDay().isBefore(today.minusDays(1)) ? 0 : progress.currentDayStreak();
            case FOLLOWERS_GAINED -> progress.followersGained();
            case CHALLENGES_SENT -> progress.challengesSent();
            case IMAGE_CORRECT -> progress.imageCorrectTotal();
            case EARNED_BADGES -> progress.badges().size();
            case ONE_SHOT -> 0;
        };
    }
}
