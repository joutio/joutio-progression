package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.DuelProgressCommand.RecordDuelCommand;
import com.joutio.progression.domain.event.DuelProgressEvent.DuelProgressChangedEvent;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelProgress;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static com.joutio.progression.domain.aggregate.AggregateMatchers.only;

class DuelProgressAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private final AggregateTestFixture<DuelProgressAggregate> fixture =
            new AggregateTestFixture<>(DuelProgressAggregate.class);

    @Test
    void firstWin_movesEloWithTheFixedK_andUpdatesTheRecord() {
        fixture.givenNoPriorActivity()
                .when(RecordDuelCommand.of("u1", "g1", "u2", 200, DuelOutcome.WIN, 120, DAY))
                .expectEventsMatching(only(DuelProgressChangedEvent.class, event -> event.rated()
                        && event.ratingDelta() == 10
                        && event.progress().equals(new DuelProgress("u1", 210, 210, 1, 1, 0, 0, 1, 1, 120, 0))));
    }

    @Test
    void lossAndDraw_resetTheWinStreak_andKeepThePeak() {
        DuelProgress before = new DuelProgress("u1", 250, 260, 5, 4, 0, 1, 3, 3, 150, 0);
        fixture.given(changed("g0", "u3", before, true))
                .when(RecordDuelCommand.of("u1", "g1", "u2", 250, DuelOutcome.DRAW, 80, DAY))
                .expectEventsMatching(only(DuelProgressChangedEvent.class, event ->
                        event.progress().currentWinStreak() == 0 && event.progress().draws() == 1
                                && event.progress().peakRating() == 260 && event.progress().bestScore() == 150));
    }

    @Test
    void thirdDuelAgainstTheSameOpponentTheSameDay_isNotRated() {
        DuelProgress before = new DuelProgress("u1", 220, 220, 2, 2, 0, 0, 2, 2, 100, 1);
        fixture.given(changed("g1", "u2", before, true), changed("g2", "u2", before, true))
                .when(RecordDuelCommand.of("u1", "g3", "u2", 200, DuelOutcome.WIN, 100, DAY))
                .expectEventsMatching(only(DuelProgressChangedEvent.class, event -> !event.rated()
                        && event.ratingDelta() == 0 && event.progress().rating() == 220
                        && event.progress().wins() == 3 && event.progress().ratedGames() == 2
                        && event.progress().version() == 2));
    }

    @Test
    void sameGame_isCountedOnce() {
        fixture.given(changed("g1", "u2", DuelProgress.initial("u1"), true))
                .when(RecordDuelCommand.of("u1", "g1", "u2", 200, DuelOutcome.WIN, 100, DAY))
                .expectNoEvents();
    }

    private static DuelProgressChangedEvent changed(String gameId, String opponentId, DuelProgress progress,
                                                    boolean rated) {
        return new DuelProgressChangedEvent("u1", gameId, opponentId, DAY, progress, 0, rated, AT);
    }
}
