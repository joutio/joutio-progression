package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.GameRewardRepositoryPort;
import com.joutio.progression.application.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TopicProgress;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResourceProjectionsTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final GameIdentifier GAME = new GameIdentifier("g1");

    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);

    @Test
    void topicProgress_appliesTheFact() {
        TopicProgressRepositoryPort topics = mock(TopicProgressRepositoryPort.class);
        when(topics.find(PLAYER, TOPIC)).thenReturn(Optional.empty());
        TopicProgressEvent.TopicXpAwardedEvent event =
                new TopicProgressEvent.TopicXpAwardedEvent(PLAYER, TOPIC, GAME, new Xp(150), new Xp(50), AT);

        new TopicProgressProjection(topics).on(event, 0);

        verify(topics).save(new TopicProgress(PLAYER, TOPIC, new Xp(150), 1, 0));
    }

    @Test
    void gameReward_isAssembledFromTheFacts_atItsOwnRowVersion() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        GameReward counted = new GameReward(GAME, PLAYER, new Xp(150), new Xp(50), null, EloChange.none(), false, List.of(), List.of(), null, 0);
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
                AT));

        verify(rewards).save(new GameReward(GAME, PLAYER, new Xp(150), new Xp(50), new EloRating(210), new EloChange(10), true, List.of(), List.of(), null, 1));
    }

    @Test
    void theTiersADuelReaches_areKeptInOrder() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        GameReward awarded = new GameReward(GAME, PLAYER, new Xp(600), Xp.none(), null, EloChange.none(), false,
                List.of(), List.of(MasteryTier.FER), null, 1);
        when(rewards.find(PLAYER, GAME)).thenReturn(Optional.of(awarded));

        new GameRewardProjection(rewards, emitter).on(new TopicProgressEvent.MasteryTierReachedEvent(PLAYER,
                new TopicIdentifier("t1"), GAME, MasteryTier.BRONZE, AT));

        verify(rewards).save(new GameReward(GAME, PLAYER, new Xp(600), Xp.none(), null, EloChange.none(), false,
                List.of(), List.of(MasteryTier.FER, MasteryTier.BRONZE), null, 2));
    }

    @Test
    void aCountedDuel_keepsTheStreakDayItOpened() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        when(rewards.find(PLAYER, GAME)).thenReturn(Optional.empty());

        new GameRewardProjection(rewards, emitter).on(new BadgeProgressEvent.DuelCountedEvent(PLAYER, GAME,
                new TopicIdentifier("t1"), new DuelPerformance(new GameScore(100), DuelOutcome.WIN, new AnswerCount(0),
                new AnswerCount(0)), LocalDate.of(2026, 12, 1), 4, AT));

        verify(rewards).save(new GameReward(GAME, PLAYER, Xp.none(), Xp.none(), null, EloChange.none(), false,
                List.of(), List.of(), 4, 0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void aCountedDuel_isPushedToThePlayerAndToTheOpponentWatchingTheirRewards() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        when(rewards.find(PLAYER, GAME)).thenReturn(Optional.empty());

        new GameRewardProjection(rewards, emitter).on(new DuelProgressEvent.DuelRecordedEvent(PLAYER, GAME,
                new PlayerIdentifier("u2"), DuelOutcome.WIN, new GameScore(100), new EloRating(200), new EloChange(10),
                true, LocalDate.of(2026, 12, 1), AT));

        ArgumentCaptor<Predicate<ProgressionQuery.WatchGameRewardsQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(ProgressionQuery.WatchGameRewardsQuery.class), filter.capture(), any(GameReward.class));
        assertThat(filter.getValue().test(new ProgressionQuery.WatchGameRewardsQuery(PLAYER))).isTrue();
        assertThat(filter.getValue().test(new ProgressionQuery.WatchGameRewardsQuery(new PlayerIdentifier("u2")))).isTrue();
        assertThat(filter.getValue().test(new ProgressionQuery.WatchGameRewardsQuery(new PlayerIdentifier("u3")))).isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    void awardedXp_isPushedOnlyToThePlayerWatchingTheirRewards() {
        GameRewardRepositoryPort rewards = mock(GameRewardRepositoryPort.class);
        when(rewards.find(PLAYER, GAME)).thenReturn(Optional.empty());

        new GameRewardProjection(rewards, emitter).on(
                new TopicProgressEvent.TopicXpAwardedEvent(PLAYER, TOPIC, GAME, new Xp(150), new Xp(50), AT));

        ArgumentCaptor<Predicate<ProgressionQuery.WatchGameRewardsQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(ProgressionQuery.WatchGameRewardsQuery.class), filter.capture(), any(GameReward.class));
        assertThat(filter.getValue().test(new ProgressionQuery.WatchGameRewardsQuery(PLAYER))).isTrue();
        assertThat(filter.getValue().test(new ProgressionQuery.WatchGameRewardsQuery(new PlayerIdentifier("u2")))).isFalse();
    }
}
