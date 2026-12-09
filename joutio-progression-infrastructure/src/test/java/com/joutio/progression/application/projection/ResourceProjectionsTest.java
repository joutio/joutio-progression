package com.joutio.progression.application.projection;

import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.Xp;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TopicProgress;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;

class ResourceProjectionsTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final GameIdentifier GAME = new GameIdentifier("g1");

    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);

    @Test
    @SuppressWarnings("unchecked")
    void topicProgress_appliesTheFact_andEmitsIt() {
        TopicProgressRepositoryPort topics = mock(TopicProgressRepositoryPort.class);
        when(topics.find(PLAYER, TOPIC)).thenReturn(Optional.empty());
        TopicProgressEvent.TopicXpAwardedEvent event =
                new TopicProgressEvent.TopicXpAwardedEvent(PLAYER, TOPIC, GAME, new Xp(150), new Xp(50), AT);

        new TopicProgressProjection(topics, emitter).on(event, 0, AT);

        verify(topics).save(new TopicProgress(PLAYER, TOPIC, new Xp(150), 1, 0));
        ArgumentCaptor<Predicate<ProgressionQuery.GetTopicProgressQuery>> filter =
                ArgumentCaptor.forClass(Predicate.class);
        ArgumentCaptor<EventEnvelope> envelope = ArgumentCaptor.forClass(EventEnvelope.class);
        verify(emitter).emit(eq(ProgressionQuery.GetTopicProgressQuery.class), filter.capture(), envelope.capture());
        assertThat(filter.getValue().test(new ProgressionQuery.GetTopicProgressQuery(PLAYER, TOPIC))).isTrue();
        assertThat(envelope.getValue().aggregateId()).isEqualTo("u1:t1");
        assertThat(envelope.getValue().payload()).isSameAs(event);
    }

    @Test
    void gameReward_isAssembledFromTheFacts_atItsOwnRowVersion() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        GameReward counted = new GameReward(GAME, PLAYER, new Xp(150), new Xp(50), null, EloChange.none(), false, List.of(), 0);
        when(rewards.find(PLAYER, GAME)).thenReturn(Optional.of(counted));

        new GameRewardProjection(rewards, emitter).on(new DuelProgressEvent.DuelRecordedEvent(
                PLAYER,
                GAME,
                new PlayerIdentifier("u2"),
                DuelOutcome.WIN,
                new GameScore(100),
                new EloRating(200),
                new EloChange(10),
                true,
                LocalDate.of(2026, 12, 1),
                AT), AT);

        verify(rewards).save(new GameReward(GAME, PLAYER, new Xp(150), new Xp(50), new EloRating(210), new EloChange(10), true, List.of(), 1));
    }
}
