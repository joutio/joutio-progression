package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.BadgeProgressCommand.RecordBadgeCounterCommand;
import com.joutio.progression.domain.command.BadgeProgressCommand.RecordDuelForBadgesCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeProgressChangedEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeMetric;
import com.joutio.progression.domain.model.BadgeProgress;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import static com.joutio.progression.domain.aggregate.AggregateMatchers.has;

/**
 * Les badges sont évalués sur les compteurs à jour. L'état de départ est posé par un seul événement d'état, au lieu de
 * rejouer l'historique.
 */
class BadgeProgressAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.of(2026, 3, 1);

    private final AggregateTestFixture<BadgeProgressAggregate> fixture =
            new AggregateTestFixture<>(BadgeProgressAggregate.class);

    @Test
    void firstWin_isEarnedWithItsGame_andTheStateCarriesIt() {
        fixture.givenNoPriorActivity()
                .when(duel("g1", "t1", 40, 40, true, 2, DAY))
                .expectEventsMatching(earned(Badge.FIRST_WIN, "g1"));
        fixture.givenNoPriorActivity()
                .when(duel("g1", "t1", 40, 40, true, 2, DAY))
                .expectEventsMatching(has(BadgeProgressChangedEvent.class, event ->
                        event.progress().humanWins() == 1 && event.progress().badges().contains(Badge.FIRST_WIN)));
    }

    @Test
    void earnedBadges_carryTheWholeState_atTheirOwnVersion() {
        fixture.given(state(1, 0, 0, Map.of("t1", 10)))
                .when(duel("g1", "t1", 160, 160, true, 2, DAY))
                .expectEventsMatching(has(BadgeEarnedEvent.class, event -> event.badge() == Badge.PERFECT
                        && event.progress().badges().contains(Badge.PERFECT)
                        && "u1".equals(event.progress().userId()) && event.progress().version() >= 2));
        fixture.given(state(1, 0, 0, Map.of("t1", 10)))
                .when(duel("g1", "t1", 160, 160, true, 2, DAY))
                .expectEventsMatching(has(BadgeProgressChangedEvent.class, event -> event.progress().version() == 1));
    }

    @Test
    void exploits_inOneDuel() {
        fixture.givenNoPriorActivity().when(duel("g1", "t1", 160, 160, true, 2, DAY))
                .expectEventsMatching(earned(Badge.PERFECT, "g1"));
        fixture.givenNoPriorActivity().when(duel("g1", "t1", 40, 40, false, 5, DAY))
                .expectEventsMatching(earned(Badge.LIGHTNING, "g1"));
    }

    @Test
    void humanGameAtZeroXp_earnsMasteryIron() {
        fixture.givenNoPriorActivity().when(duel("g1", "t1", 0, 0, false, 0, DAY))
                .expectEventsMatching(earned(Badge.MASTER_FER, "g1"));
    }

    @Test
    void volumeAndMastery_thresholds() {
        fixture.given(state(Badge.DUELIST_BRONZE.target() - 1, 0, 0, Map.of("t1", 30)))
                .when(duel("g9", "t1", 30, 30, false, 0, DAY))
                .expectEventsMatching(earned(Badge.DUELIST_BRONZE, "g9"));
        fixture.given(state(1, 0, 0, Map.of("t1", Badge.MASTER_BRONZE.target() - 100)))
                .when(duel("g9", "t1", 150, 40, true, 2, DAY))
                .expectEventsMatching(earned(Badge.MASTER_BRONZE, "g9"));
        fixture.given(state(7, 0, 0, Map.of("t1", 10, "t2", 10, "t3", 10, "t4", 10, "t5", 10, "t6", 10, "t7", 10)))
                .when(duel("g9", "t8", 30, 30, false, 0, DAY))
                .expectEventsMatching(earned(Badge.EXPLORER_BRONZE, "g9"));
    }

    @Test
    void winStreak_isGlobalAcrossTopics() {
        fixture.given(state(2, 2, 2, Map.of("t1", 20, "t2", 20)))
                .when(duel("g3", "t3", 20, 30, true, 0, DAY))
                .expectEventsMatching(earned(Badge.SERIES_FER, "g3"));
    }

    @Test
    void threeConsecutiveDays_earnAssiduityIron() {
        BadgeProgress twoDays = new BadgeProgress("u1", 2, 0, 0, 0, 0, 0, 0, Map.of("t1", 20), 2, 2, DAY.plusDays(1),
                0, 0, Set.of(Badge.MASTER_FER), 0);
        fixture.given(new BadgeProgressChangedEvent("u1", "seed", twoDays, AT))
                .when(duel("g3", "t1", 10, 10, false, 0, DAY.plusDays(2)))
                .expectEventsMatching(earned(Badge.ASSIDUITY_FER, "g3"));
    }

    @Test
    void counters_earnBadgesWithoutGame_onceBySource() {
        BadgeProgress oneChallenge = BadgeProgress.initial("u1").afterCounter(BadgeMetric.CHALLENGES_SENT);
        fixture.given(new BadgeProgressChangedEvent("u1", "CHALLENGES_SENT:r1", oneChallenge, AT))
                .when(RecordBadgeCounterCommand.of("u1", BadgeMetric.CHALLENGES_SENT, "r2"))
                .expectEventsMatching(earned(Badge.CHALLENGES_FER, null));
        fixture.given(new BadgeProgressChangedEvent("u1", "CHALLENGES_SENT:r1", oneChallenge, AT))
                .when(RecordBadgeCounterCommand.of("u1", BadgeMetric.CHALLENGES_SENT, "r1"))
                .expectNoEvents();
    }

    @Test
    void sameGame_isCountedOnce() {
        fixture.given(new BadgeProgressChangedEvent("u1", "game:g1", BadgeProgress.initial("u1"), AT))
                .when(duel("g1", "t1", 100, 100, true, 2, DAY))
                .expectNoEvents();
    }

    private static BadgeProgressChangedEvent state(int humanDuels, int humanWins, int winStreak,
                                                   Map<String, Integer> xpByTopic) {
        return new BadgeProgressChangedEvent("u1", "seed", new BadgeProgress(null, humanDuels, humanWins, winStreak,
                winStreak, 0, 0, 0, xpByTopic, 1, 1, DAY.minusDays(10), 0, 0, Set.of(Badge.MASTER_FER), 0), AT);
    }

    private static RecordDuelForBadgesCommand duel(String gameId, String topicId, int xp, int score, boolean won,
                                                   int fastAnswers, LocalDate day) {
        return RecordDuelForBadgesCommand.of("u1", gameId, topicId, xp, score, won, fastAnswers, 0, day);
    }

    private static org.hamcrest.Matcher<? extends java.util.List<? super org.axonframework.eventhandling.EventMessage<?>>>
            earned(Badge badge, String gameId) {
        return has(BadgeEarnedEvent.class, event -> event.badge() == badge
                && java.util.Objects.equals(event.gameId(), gameId));
    }
}
