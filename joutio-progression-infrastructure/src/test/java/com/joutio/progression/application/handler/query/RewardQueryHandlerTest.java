package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardGrant;
import com.joutio.progression.domain.model.RewardSource;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.RewardQuery;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RewardQueryHandlerTest {

    private final PlayerRewardRepositoryPort repository = mock(PlayerRewardRepositoryPort.class);
    private final RewardQueryHandler handler = new RewardQueryHandler(repository);

    @Test
    void returnsTheStoredRewards() {
        RewardGrant grant = new RewardGrant(
                RewardCode.MICAH_AVATAR, RewardSource.BADGE, Instant.parse("2026-10-23T10:00:00Z"));
        when(repository.find("user-1")).thenReturn(Optional.of(new PlayerRewards("user-1", List.of(grant), 3)));

        PlayerRewards rewards = handler.handle(new RewardQuery.GetRewardsQuery("user-1"));

        assertThat(rewards.rewards()).containsExactly(grant);
        assertThat(rewards.version()).isEqualTo(3);
        assertThat(rewards.has(RewardCode.MICAH_AVATAR)).isTrue();
    }

    @Test
    void noReward_isEmptyAtVersionMinusOne() {
        when(repository.find("user-1")).thenReturn(Optional.empty());

        PlayerRewards rewards = handler.handle(new RewardQuery.GetRewardsQuery("user-1"));

        assertThat(rewards.userId()).isEqualTo("user-1");
        assertThat(rewards.rewards()).isEmpty();
        assertThat(rewards.version()).isEqualTo(-1);
    }
}
