package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

class DuelProgressAggregateTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.parse("2026-12-01");
    private static final PlayerIdentifier OPPONENT = new PlayerIdentifier("u2");

    private final AggregateTestFixture<DuelProgressAggregate> fixture =
            new AggregateTestFixture<>(DuelProgressAggregate.class);

    @Test
    void aFirstWin_movesTheEloFromTheInitialRating() {
        fixture.givenNoPriorActivity()
                .when(record("g1", DuelOutcome.WIN))
                .expectEvents(recorded("g1", DuelOutcome.WIN, 200, 10, true));
    }

    @Test
    void sameGame_isRecordedOnce() {
        fixture.given(recorded("g1", DuelOutcome.WIN, 200, 10, true))
                .when(record("g1", DuelOutcome.WIN))
                .expectNoEvents();
    }

    @Test
    void beyondTheDailyCap_theDuelIsNotRated() {
        fixture.given(
                        recorded("g1", DuelOutcome.WIN, 200, 10, true),
                        recorded("g2", DuelOutcome.WIN, 210, 9, true))
                .when(record("g3", DuelOutcome.WIN))
                .expectEvents(recorded("g3", DuelOutcome.WIN, 219, 0, false));
    }

    @Test
    void theCap_isPerDay() {
        DuelProgressCommand.RecordDuelCommand nextDay = DuelProgressCommand.RecordDuelCommand.of(
                PLAYER,
                new GameIdentifier("g3"),
                OPPONENT,
                EloRating.initial(),
                performance(100, DuelOutcome.LOSS),
                DAY.plusDays(1),
                AT);
        fixture.given(
                        recorded("g1", DuelOutcome.WIN, 200, 10, true),
                        recorded("g2", DuelOutcome.WIN, 210, 9, true))
                .when(nextDay)
                .expectEventsMatching(org.axonframework.test.matchers.Matchers.payloadsMatching(
                        org.axonframework.test.matchers.Matchers.exactSequenceOf(
                                org.axonframework.test.matchers.Matchers.predicate(
                                        event -> ((DuelProgressEvent.DuelRecordedEvent) event).rated()),
                                org.axonframework.test.matchers.Matchers.andNoMore())));
    }

    private static DuelProgressCommand.RecordDuelCommand record(String gameId, DuelOutcome outcome) {
        return DuelProgressCommand.RecordDuelCommand.of(
                PLAYER,
                new GameIdentifier(gameId),
                OPPONENT,
                EloRating.initial(),
                performance(100, outcome),
                DAY,
                AT);
    }

    private static DuelProgressEvent.DuelRecordedEvent recorded(String gameId,
                                                                DuelOutcome outcome,
                                                                int ratingBefore,
                                                                int change,
                                                                boolean rated) {
        return new DuelProgressEvent.DuelRecordedEvent(
                PLAYER,
                new GameIdentifier(gameId),
                OPPONENT,
                outcome,
                new GameScore(100),
                new EloRating(ratingBefore),
                new EloChange(change),
                rated,
                DAY,
                AT);
    }

    private static DuelPerformance performance(int score, DuelOutcome outcome) {
        return new DuelPerformance(new GameScore(score), outcome, AnswerCount.none(), AnswerCount.none());
    }
}
