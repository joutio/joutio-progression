package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.RewardQuery;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

class RewardQueryHandlerTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");

    private final PlayerRewardRepositoryPort repository = mock(PlayerRewardRepositoryPort.class);
    private final RewardQueryHandler handler = new RewardQueryHandler(repository);

    @Test
    void noReward_isEmptyAtVersionMinusOne() {
        when(repository.find(PLAYER)).thenReturn(Optional.empty());

        PlayerRewards rewards = handler.handle(new RewardQuery.GetRewardsQuery(PLAYER));

        assertThat(rewards).isEqualTo(PlayerRewards.initial(PLAYER));
    }
}
