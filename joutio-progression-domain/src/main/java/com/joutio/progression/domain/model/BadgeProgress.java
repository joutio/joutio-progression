package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Les compteurs des badges d'un joueur et les badges acquis : l'état de {@code BadgeProgressAggregate}, porté entier
 * par chacun de ses événements. Seuls les duels entre humains comptent.
 *
 * @param xpByTopic      XP des duels humains par sujet (badges de maîtrise et de sujets joués)
 * @param longestDayStreak meilleure série de jours joués (badges d'assiduité)
 */
public record BadgeProgress(
        int humanDuels,
        int humanWins,
        int currentWinStreak,
        int bestWinStreak,
        int perfectDuels,
        int fastAnswersTotal,
        int imageCorrectTotal,
        Map<String, Integer> xpByTopic,
        int currentDayStreak,
        int longestDayStreak,
        @Nullable LocalDate lastActiveDay,
        int followersGained,
        int challengesSent,
        Set<Badge> badges
) {

    public BadgeProgress {
        xpByTopic = Map.copyOf(xpByTopic);
        badges = badges.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(badges));
    }

    public static BadgeProgress initial() {
        return new BadgeProgress(0, 0, 0, 0, 0, 0, 0, Map.of(), 0, 0, null, 0, 0, Set.of());
    }

    /** Les compteurs après un duel humain. */
    public BadgeProgress afterDuel(String topicId, int xp, int gameScore, boolean won, int fastAnswers,
                                   int imageCorrectAnswers, LocalDate day) {
        Map<String, Integer> topics = new HashMap<>(xpByTopic);
        topics.merge(topicId, xp, Integer::sum);
        PlayerActivity activity = ActivityRules.advance(
                new PlayerActivity(null, currentDayStreak, longestDayStreak, lastActiveDay), day);
        int winStreak = won ? currentWinStreak + 1 : 0;
        return new BadgeProgress(
                humanDuels + 1,
                humanWins + (won ? 1 : 0),
                winStreak,
                Math.max(bestWinStreak, winStreak),
                perfectDuels + (gameScore >= ProgressionRules.PERFECT_SCORE ? 1 : 0),
                fastAnswersTotal + fastAnswers,
                imageCorrectTotal + imageCorrectAnswers,
                topics,
                activity.currentStreak(),
                activity.longestStreak(),
                activity.lastActiveDate(),
                followersGained,
                challengesSent,
                badges);
    }

    /** Les compteurs après un fait hors duel (abonné gagné, défi abouti). */
    public BadgeProgress afterCounter(BadgeMetric metric) {
        return new BadgeProgress(humanDuels, humanWins, currentWinStreak, bestWinStreak, perfectDuels,
                fastAnswersTotal, imageCorrectTotal, xpByTopic, currentDayStreak, longestDayStreak, lastActiveDay,
                followersGained + (metric == BadgeMetric.FOLLOWERS_GAINED ? 1 : 0),
                challengesSent + (metric == BadgeMetric.CHALLENGES_SENT ? 1 : 0),
                badges);
    }

    public BadgeProgress withBadges(Set<Badge> earned) {
        if (earned.isEmpty()) {
            return this;
        }
        Set<Badge> all = EnumSet.noneOf(Badge.class);
        all.addAll(badges);
        all.addAll(earned);
        return new BadgeProgress(humanDuels, humanWins, currentWinStreak, bestWinStreak, perfectDuels,
                fastAnswersTotal, imageCorrectTotal, xpByTopic, currentDayStreak, longestDayStreak, lastActiveDay,
                followersGained, challengesSent, all);
    }

    /** Faits du duel qui vient d'être compté, pour {@link BadgeRules#evaluate}. */
    public BadgeRules.DuelFacts duelFacts(String topicId, int gameScore, boolean won, int fastAnswers) {
        return new BadgeRules.DuelFacts(gameScore, won, fastAnswers, humanDuels, humanWins,
                xpByTopic.getOrDefault(topicId, 0), currentWinStreak,
                (int) xpByTopic.values().stream().filter(value -> value > 0).count(), perfectDuels, fastAnswersTotal,
                longestDayStreak, imageCorrectTotal, false);
    }

    public BadgeRules.CounterFacts counterFacts() {
        return new BadgeRules.CounterFacts(followersGained, challengesSent);
    }
}
