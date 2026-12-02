package com.joutio.progression.application.service;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameRewardResponse;
import com.joutio.progression.domain.model.PlayerUnlocks;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardVersionPort;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameRewardServiceTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final GameRewardRepositoryPort rows = mock(GameRewardRepositoryPort.class);
    private final DuelProgressRepositoryPort duels = mock(DuelProgressRepositoryPort.class);
    private final UnlockRepositoryPort unlocks = mock(UnlockRepositoryPort.class);
    private final GameRewardVersionPort versions = mock(GameRewardVersionPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final GameRewardService service = new GameRewardService(rows, duels, unlocks, versions, emitter);

    @Test
    void reward_composesXpEloBothPlayersAndTheBadgesOfTheGame() {
        when(rows.findByGame("g1")).thenReturn(List.of(
                new GameReward("g1", "u1", "t1", 150, 100, false, 900, 210, 10, true),
                new GameReward("g1", "u2", "t1", 60, 60, false, 300, 190, -10, true)));
        when(duels.findAll(List.of("u1"))).thenReturn(Map.of("u1", new DuelProgress(210, 230, 4, 3, 0, 1, 1, 2, 140)));
        when(unlocks.findByUserId("u1")).thenReturn(new PlayerUnlocks("u1", List.of(), List.of(
                new BadgeUnlock("u1", Badge.FIRST_WIN, AT, "g1"), new BadgeUnlock("u1", Badge.PERFECT, AT, "g0"))));
        when(versions.current("g1")).thenReturn(4L);

        GameRewardResponse reward = service.read("g1", "u1").orElseThrow();

        assertThat(reward.xp()).isEqualTo(150);
        assertThat(reward.victoryBonus()).isEqualTo(50);
        assertThat(reward.rating()).isEqualTo(210);
        assertThat(reward.opponentRating()).isEqualTo(190);
        assertThat(reward.opponentEloDelta()).isEqualTo(-10);
        assertThat(reward.topicXp()).isEqualTo(900);
        assertThat(reward.peakRating()).isEqualTo(230);
        assertThat(reward.badges()).extracting(badge -> badge.code()).containsExactly("FIRST_WIN");
        assertThat(reward.version()).isEqualTo(4);
    }

    @Test
    void aPlayerWithoutXpYet_hasNoReward() {
        when(rows.findByGame("g1")).thenReturn(List.of(new GameReward("g1", "u1", null, 0, 0, false, 0, 210, 10, true)));

        assertThat(service.read("g1", "u1")).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void change_isEmittedToEachRewardedPlayer() {
        when(versions.increment("g1")).thenReturn(5L);
        when(rows.findByGame("g1")).thenReturn(List.of(
                new GameReward("g1", "u1", "t1", 150, 100, false, 900, null, 0, false),
                new GameReward("g1", "u2", "t1", 60, 60, false, 300, null, 0, false)));
        when(duels.findAll(any())).thenReturn(Map.of());
        when(unlocks.findByUserId(any())).thenAnswer(call -> new PlayerUnlocks(call.getArgument(0), List.of(), List.of()));

        service.changed("g1");

        verify(emitter, times(2)).emit(eq(GetGameRewardQuery.class), any(Predicate.class), any(GameRewardResponse.class));
    }
}
