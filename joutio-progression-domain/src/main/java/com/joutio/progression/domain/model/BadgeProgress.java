package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Les compteurs des badges d'un joueur et les badges acquis : l'état de {@code BadgeProgressAggregate}, porté entier
 * par chacun de ses événements et servi tel quel par la ressource {@code badge-progress}. Seuls les duels entre humains
 * comptent.
 *
 * @param xpByTopic        XP des duels humains par sujet (badges de maîtrise et de sujets joués)
 * @param longestDayStreak meilleure série de jours joués (badges d'assiduité)
 * @param badges           badges acquis, dans l'ordre du catalogue
 * @param version          séquence du dernier événement de l'agrégat (-1 : aucun fait compté)
 */
public record BadgeProgress(
        String userId,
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
        Set<Badge> badges,
        long version
) {

    public BadgeProgress {
        xpByTopic = Map.copyOf(xpByTopic);
        badges = badges.isEmpty() ? Set.of() : Collections.unmodifiableSet(EnumSet.copyOf(badges));
    }

    /** Un joueur sans fait compté : version -1. */
    public static BadgeProgress initial(String userId) {
        return new BadgeProgress(userId, 0, 0, 0, 0, 0, 0, 0, Map.of(), 0, 0, null, 0, 0, Set.of(), -1);
    }

    /** Les mêmes compteurs, au joueur et à la version donnés. */
    public BadgeProgress at(String userId, long version) {
        return new BadgeProgress(userId, humanDuels, humanWins, currentWinStreak, bestWinStreak, perfectDuels,
                fastAnswersTotal, imageCorrectTotal, xpByTopic, currentDayStreak, longestDayStreak, lastActiveDay,
                followersGained, challengesSent, badges, version);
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
                userId,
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
                badges,
                version);
    }

    /** Les compteurs après un fait hors duel (abonné gagné, défi abouti). */
    public BadgeProgress afterCounter(BadgeMetric metric) {
        return new BadgeProgress(userId, humanDuels, humanWins, currentWinStreak, bestWinStreak, perfectDuels,
                fastAnswersTotal, imageCorrectTotal, xpByTopic, currentDayStreak, longestDayStreak, lastActiveDay,
                followersGained + (metric == BadgeMetric.FOLLOWERS_GAINED ? 1 : 0),
                challengesSent + (metric == BadgeMetric.CHALLENGES_SENT ? 1 : 0),
                badges, version);
    }

    public BadgeProgress withBadges(Set<Badge> earned) {
        if (earned.isEmpty()) {
            return this;
        }
        Set<Badge> all = EnumSet.noneOf(Badge.class);
        all.addAll(badges);
        all.addAll(earned);
        return new BadgeProgress(userId, humanDuels, humanWins, currentWinStreak, bestWinStreak, perfectDuels,
                fastAnswersTotal, imageCorrectTotal, xpByTopic, currentDayStreak, longestDayStreak, lastActiveDay,
                followersGained, challengesSent, all, version);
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
