package com.joutio.progression.domain.model;

import com.joutio.progression.domain.identifier.TopicIdentifier;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Règles d'attribution : seuils par métrique, exploits, cascade de collection, aucun badge attribué deux fois. */
class BadgeRulesTest {

    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final LocalDate DAY = LocalDate.parse("2026-12-01");

    @Test
    void aFirstLostDuel_earnsTheVolumeAndMasteryEntryBadges() {
        DuelPerformance lost = performance(30, DuelOutcome.LOSS, 0);
        BadgeCounters counters = BadgeCounters.none().afterDuel(TOPIC, lost, DAY);

        List<Badge> earned = BadgeRules.newlyEarned(counters, lost, EarnedBadges.none());

        assertEquals(List.of(Badge.DUELIST_FER, Badge.MASTER_FER), earned);
    }

    @Test
    void exploits_comeFromTheDuelItself() {
        DuelPerformance perfect = performance(GameScore.PERFECT, DuelOutcome.WIN, BadgeRules.LIGHTNING_FAST_ANSWERS);
        BadgeCounters counters = BadgeCounters.none().afterDuel(TOPIC, perfect, DAY);

        List<Badge> earned = BadgeRules.newlyEarned(counters, perfect, EarnedBadges.none());

        assertTrue(earned.contains(Badge.FIRST_WIN));
        assertTrue(earned.contains(Badge.PERFECT));
        assertTrue(earned.contains(Badge.LIGHTNING));
    }

    @Test
    void aWinStreak_earnsTheStreakMaster() {
        DuelPerformance won = performance(100, DuelOutcome.WIN, 0);
        BadgeCounters counters = BadgeCounters.none();
        EarnedBadges earned = EarnedBadges.none();
        List<Badge> last = List.of();
        for (int duel = 0; duel < BadgeRules.STREAK_MASTER_WINS; duel++) {
            counters = counters.afterDuel(TOPIC, won, DAY.plusDays(duel));
            last = BadgeRules.newlyEarned(counters, won, earned);
            for (Badge badge : last) {
                earned = earned.with(badge);
            }
        }

        assertTrue(last.contains(Badge.STREAK_MASTER));
    }

    @Test
    void aBadgeAlreadyEarned_isNeverEarnedAgain() {
        DuelPerformance lost = performance(30, DuelOutcome.LOSS, 0);
        BadgeCounters counters = BadgeCounters.none().afterDuel(TOPIC, lost, DAY);
        EarnedBadges earned = EarnedBadges.none().with(Badge.DUELIST_FER).with(Badge.MASTER_FER);

        assertEquals(List.of(), BadgeRules.newlyEarned(counters, lost, earned));
    }

    @Test
    void followers_reachTheSocialLadderOutsideADuel() {
        BadgeCounters counters = BadgeCounters.none();
        int target = Badge.ofLadder(BadgeFamily.SOCIAL, BadgeMetric.FOLLOWERS_GAINED).getFirst().target();
        for (int follower = 0; follower < target; follower++) {
            counters = counters.afterFollower();
        }

        List<Badge> earned = BadgeRules.newlyEarned(counters, null, EarnedBadges.none());

        assertTrue(earned.contains(Badge.ofLadder(BadgeFamily.SOCIAL, BadgeMetric.FOLLOWERS_GAINED).getFirst()));
        assertTrue(!earned.contains(Badge.MASTER_FER));
    }

    @Test
    void collection_unlocksInCascade() {
        Badge firstCollection = Badge.ofLadder(BadgeFamily.COLLECTION, BadgeMetric.EARNED_BADGES).getFirst();
        EarnedBadges earned = EarnedBadges.none();
        for (Badge badge : Badge.values()) {
            boolean ladder = badge.metric() != BadgeMetric.EARNED_BADGES && badge.metric() != BadgeMetric.ONE_SHOT;
            if (ladder && earned.count() < firstCollection.target() - 1) {
                earned = earned.with(badge);
            }
        }
        DuelPerformance won = performance(100, DuelOutcome.WIN, 0);
        BadgeCounters counters = BadgeCounters.none().afterDuel(TOPIC, won, DAY);

        List<Badge> newlyEarned = BadgeRules.newlyEarned(counters, won, earned);

        assertTrue(newlyEarned.contains(Badge.FIRST_WIN));
        assertTrue(newlyEarned.contains(firstCollection));
    }

    private static DuelPerformance performance(int score, DuelOutcome outcome, int fastAnswers) {
        return new DuelPerformance(
                new GameScore(score),
                outcome,
                new AnswerCount(fastAnswers),
                AnswerCount.none());
    }
}
