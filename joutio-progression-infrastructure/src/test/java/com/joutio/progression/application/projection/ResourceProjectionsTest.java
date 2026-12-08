package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.GameRewardEvent.GameRewardChangedEvent;
import com.joutio.progression.domain.event.GameRewardEvent.Source;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetBadgeProgressQuery;
import com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery;
import com.joutio.progression.domain.query.ProgressionQuery.GetTopicProgressQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Les projections des ressources écrivent le record à la séquence de l'événement, puis émettent l'événement du
 * domaine en {@link EventEnvelope} à la requête de la ressource.
 */
class ResourceProjectionsTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);

    @Test
    @SuppressWarnings("unchecked")
    void topicProgress_isStoredAtTheSequence_andItsEventEmitted() {
        TopicProgressRepositoryPort topics = mock(TopicProgressRepositoryPort.class);
        TopicProgressChangedEvent event = new TopicProgressChangedEvent("u1", "t1", "g1", 150, 100, true, false,
                new TopicProgress(null, "t1", 900, 5, 0), AT);

        new TopicProgressProjection(topics, emitter).on(event, 4, AT);

        verify(topics).save(new TopicProgress("u1", "t1", 900, 5, 4));
        ArgumentCaptor<Predicate<GetTopicProgressQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        ArgumentCaptor<EventEnvelope> envelope = ArgumentCaptor.forClass(EventEnvelope.class);
        verify(emitter).emit(eq(GetTopicProgressQuery.class), filter.capture(), envelope.capture());
        assertThat(filter.getValue().test(new GetTopicProgressQuery("u1:t1"))).isTrue();
        assertThat(filter.getValue().test(new GetTopicProgressQuery("u2:t1"))).isFalse();
        assertThat(envelope.getValue().sequenceNumber()).isEqualTo(4);
        assertThat(envelope.getValue().payload()).isSameAs(event);
    }

    @Test
    void earnedBadge_carriesTheState_andIsEmitted() {
        BadgeProgressRepositoryPort badges = mock(BadgeProgressRepositoryPort.class);
        BadgeProgress state = BadgeProgress.initial("u1").withBadges(java.util.Set.of(Badge.FIRST_WIN)).at("u1", 2);

        new BadgeProgressProjection(badges, emitter)
                .on(new BadgeEarnedEvent("u1", Badge.FIRST_WIN, AT, "g1", state), 2, AT);

        verify(badges).save(state);
        verify(emitter).emit(eq(GetBadgeProgressQuery.class), any(Predicate.class), any(EventEnvelope.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void gameReward_isEmittedUnderItsPlayerAndGameKey() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        GameReward reward = new GameReward("g1", "u1", 150, 50, 210, 10, true, 900, 230, 4, List.of(), 1);

        new GameRewardProjection(rewards, emitter)
                .on(new GameRewardChangedEvent("u1", "g1", Source.DUEL, reward, AT), 1, AT);

        verify(rewards).save(reward);
        ArgumentCaptor<Predicate<GetGameRewardQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(GetGameRewardQuery.class), filter.capture(), any(EventEnvelope.class));
        assertThat(filter.getValue().test(new GetGameRewardQuery("u1:g1"))).isTrue();
        assertThat(filter.getValue().test(new GetGameRewardQuery("u2:g1"))).isFalse();
    }
}
