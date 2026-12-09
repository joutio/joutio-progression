package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Règles d'attribution des badges, pures : à partir des compteurs à jour et, pour un duel, de ce que le joueur y a
 * fait, les badges nouvellement acquis. L'évaluation est générique par métrique : un badge est acquis dès que la valeur
 * de sa métrique ({@link BadgeCounters#value}) atteint sa cible, ajouter un palier au catalogue suffit à l'activer.
 * Les exploits viennent du duel lui-même ; la Maîtrise Fer s'obtient dès le premier duel, même à 0 XP ; la famille
 * {@code COLLECTION} se débloque en cascade.
 */
public final class BadgeRules {

    /** Bonnes réponses rapides (moins de 3 s) dans un même duel pour « Éclair ». */
    public static final int LIGHTNING_FAST_ANSWERS = 5;

    /** Victoires consécutives, tous sujets confondus, pour « Série de feu ». */
    public static final int STREAK_MASTER_WINS = 10;

    private BadgeRules() {
    }

    /**
     * Les badges nouvellement acquis, dans l'ordre du catalogue.
     *
     * @param counters les compteurs, fait compris
     * @param duel     ce que le joueur a fait dans le duel compté, {@code null} pour un fait hors duel
     * @param earned   les badges déjà acquis
     */
    public static List<Badge> newlyEarned(BadgeCounters counters, @Nullable DuelPerformance duel, EarnedBadges earned) {
        Set<Badge> owned = EnumSet.noneOf(Badge.class);
        owned.addAll(earned.badges());
        if (duel != null) {
            collectExploits(owned, counters, duel);
            owned.add(Badge.MASTER_FER);
        }
        collectReached(owned, counters);
        collectCollection(owned);
        List<Badge> newlyEarned = new ArrayList<>();
        for (Badge badge : owned) {
            if (!earned.contains(badge)) {
                newlyEarned.add(badge);
            }
        }
        return newlyEarned;
    }

    private static void collectExploits(Set<Badge> owned, BadgeCounters counters, DuelPerformance duel) {
        if (duel.outcome().won()) {
            owned.add(Badge.FIRST_WIN);
        }
        if (duel.score().perfect()) {
            owned.add(Badge.PERFECT);
        }
        if (duel.fastAnswers().value() >= LIGHTNING_FAST_ANSWERS) {
            owned.add(Badge.LIGHTNING);
        }
        if (counters.winStreak().current() >= STREAK_MASTER_WINS) {
            owned.add(Badge.STREAK_MASTER);
        }
    }

    private static void collectReached(Set<Badge> owned, BadgeCounters counters) {
        for (Badge badge : Badge.values()) {
            BadgeMetric metric = badge.metric();
            boolean measured = metric != BadgeMetric.ONE_SHOT && metric != BadgeMetric.EARNED_BADGES;
            if (measured && badge.target() <= counters.value(metric)) {
                owned.add(badge);
            }
        }
    }

    /** Le total possédé grandit à chaque badge de collection ajouté : on recommence jusqu'à stabilité. */
    private static void collectCollection(Set<Badge> owned) {
        boolean added = true;
        while (added) {
            added = false;
            for (Badge badge : Badge.values()) {
                boolean collection = badge.metric() == BadgeMetric.EARNED_BADGES;
                if (collection && badge.target() <= owned.size() && owned.add(badge)) {
                    added = true;
                }
            }
        }
    }
}
