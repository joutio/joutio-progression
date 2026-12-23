package com.joutio.progression.application.projection;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.game.domain.model.PlayerName;
import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.query.ActivityDay;
import com.joutio.progression.domain.query.ActivityQuery.WatchActivityQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Une partie comptée prolonge la série et pousse le jour joué aux veilles de chaque joueur. */
class ActivityProjectionTest {

    private static final Instant ENDED = Instant.parse("2026-12-22T10:00:00Z");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 22);
    private static final PlayerIdentifier ALICE = new PlayerIdentifier("alice");
    private static final PlayerIdentifier BOB = new PlayerIdentifier("bob");
    private static final GameIdentifier GAME = new GameIdentifier("g1");

    private final ActivityRepositoryPort activities = mock(ActivityRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final ActivityProjection projection = new ActivityProjection(activities, ZoneOffset.UTC, emitter);

    @Test
    @SuppressWarnings("unchecked")
    void a_counted_game_pushes_its_day_to_the_watch_of_each_player() {
        when(activities.countGame(any(), eq(DAY), eq(GAME))).thenReturn(true);
        when(activities.findStreak(any())).thenReturn(Optional.empty());
        when(activities.findDays(ALICE, DAY, DAY)).thenReturn(List.of(new ActivityDay(DAY, 2)));
        when(activities.findDays(BOB, DAY, DAY)).thenReturn(List.of(new ActivityDay(DAY, 1)));

        projection.on(ended());

        verify(activities).saveStreak(ALICE, DayStreak.none().after(DAY));
        ArgumentCaptor<Predicate<WatchActivityQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(WatchActivityQuery.class), filter.capture(), eq(new ActivityDay(DAY, 2)));
        assertThat(filter.getValue().test(new WatchActivityQuery(ALICE))).isTrue();
        assertThat(filter.getValue().test(new WatchActivityQuery(BOB))).isFalse();
        verify(emitter).emit(eq(WatchActivityQuery.class), any(Predicate.class), eq(new ActivityDay(DAY, 1)));
    }

    @Test
    void a_game_already_counted_pushes_nothing() {
        when(activities.countGame(any(), eq(DAY), eq(GAME))).thenReturn(false);

        projection.on(ended());

        verify(emitter, never()).emit(any(Class.class), any(Predicate.class), any());
    }

    private static GameEvent.GameEndedEvent ended() {
        return new GameEvent.GameEndedEvent(
                new com.joutio.game.domain.identifier.GameIdentifier("g1"),
                null,
                new com.joutio.game.domain.identifier.PlayerIdentifier("alice"),
                new PlayerName("A"),
                new com.joutio.game.domain.identifier.PlayerIdentifier("bob"),
                new PlayerName("B"),
                new com.joutio.game.domain.identifier.TopicIdentifier("t1"),
                100, 60, 5, 3, 3, 1, 1, 0,
                ENDED);
    }
}
