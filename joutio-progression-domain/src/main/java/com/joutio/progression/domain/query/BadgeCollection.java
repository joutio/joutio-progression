package com.joutio.progression.domain.query;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeFamily;
import com.joutio.progression.domain.model.BadgeMetric;
import com.joutio.progression.domain.model.BadgeTier;
import org.jmolecules.architecture.cqrs.QueryModel;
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
 * Collection de badges d'un joueur ({@code GetBadgeCollectionQuery}) : tout le catalogue, paliers verrouillés compris,
 * groupé par famille, avec la progression de chaque compteur et la date des badges acquis.
 *
 * @param earnedCount badges acquis
 * @param totalCount  taille du catalogue
 */
@QueryModel
public record BadgeCollection(int earnedCount, int totalCount, List<Family> families) {

    public record Family(BadgeFamily family, List<Item> badges) {
    }

    /**
     * @param metric   compteur mesuré
     * @param progress valeur courante du compteur, plafonnée à {@code target} ({@code target} si acquis)
     * @param earnedAt date d'obtention, {@code null} si le badge n'est pas acquis
     */
    public record Item(
            Badge code,
            String label,
            BadgeTier tier,
            BadgeMetric metric,
            int target,
            boolean earned,
            int progress,
            @Nullable Instant earnedAt
    ) {
    }

    /** {@code today} : jour local du joueur, pour la série d'assiduité <b>courante</b> (0 après un jour manqué). */
    public static BadgeCollection of(BadgeProgress progress, List<BadgeUnlock> unlocks, LocalDate today) {
        Map<Badge, Instant> earnedAt = new EnumMap<>(Badge.class);
        unlocks.forEach(unlock -> earnedAt.put(unlock.badge(), unlock.earnedAt()));
        Set<Badge> earned = new HashSet<>(progress.badges().badges());
        earned.addAll(earnedAt.keySet());
        List<Family> families = Arrays.stream(BadgeFamily.values())
                .map(family -> new Family(family, Badge.ofFamily(family).stream()
                        .map(badge -> item(badge, progress, earned.contains(badge), earnedAt.get(badge), today))
                        .toList()))
                .toList();
        return new BadgeCollection(earned.size(), Badge.values().length, families);
    }

    private static Item item(Badge badge,
                             BadgeProgress progress,
                             boolean acquired,
                             @Nullable Instant earnedAt,
                             LocalDate today) {
        int current;
        if (acquired && badge.isOneShot()) {
            current = badge.target();
        } else {
            current = metricValue(badge.metric(), progress, today);
        }
        return new Item(badge, badge.label(), badge.tier(), badge.metric(), badge.target(), acquired,
                Math.min(current, badge.target()), earnedAt);
    }

    /** La série d'assiduité affichée est la série en cours ; les badges de collection comptent les badges acquis. */
    private static int metricValue(BadgeMetric metric, BadgeProgress progress, LocalDate today) {
        if (metric == BadgeMetric.DAILY_STREAK) {
            return progress.counters().dayStreak().currentAt(today);
        }
        if (metric == BadgeMetric.EARNED_BADGES) {
            return progress.badges().count();
        }
        return progress.counters().value(metric);
    }
}
