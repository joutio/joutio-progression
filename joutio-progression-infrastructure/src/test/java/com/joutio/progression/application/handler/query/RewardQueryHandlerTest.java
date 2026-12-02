package com.joutio.progression.application.handler.query;

import org.axonframework.queryhandling.QueryUpdateEmitter;
import com.joutio.progression.domain.port.out.LiveVersionPort;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardGrant;
import com.joutio.progression.domain.model.RewardSource;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.RewardQuery;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RewardQueryHandlerTest {

    private final PlayerRewardRepositoryPort repository = mock(PlayerRewardRepositoryPort.class);
    private final RewardQueryHandler handler = new RewardQueryHandler(new PlayerLiveViews(
            mock(DuelProgressRepositoryPort.class), mock(BadgeProgressRepositoryPort.class),
            repository, mock(LiveVersionPort.class), mock(QueryUpdateEmitter.class)));

    @Test
    void returnsPersistedRewards() {
        RewardGrant grant = new RewardGrant(
                RewardCode.MICAH_AVATAR, RewardSource.BADGE, Instant.parse("2026-10-23T10:00:00Z"));
        when(repository.findRewards("user-1")).thenReturn(List.of(grant));

        PlayerRewards rewards = handler.handle(new RewardQuery.GetPlayerRewardsQuery("user-1"));

        assertThat(rewards.userId()).isEqualTo("user-1");
        assertThat(rewards.rewards()).containsExactly(grant);
        assertThat(rewards.has(RewardCode.MICAH_AVATAR)).isTrue();
    }
}
