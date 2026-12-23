package com.joutio.progression.application.handler.query;

import com.joutio.progression.application.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.RewardQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Les récompenses débloquées, telles que la projection les stocke. */
@Component
public class RewardQueryHandler {

    private final PlayerRewardRepositoryPort rewards;

    public RewardQueryHandler(PlayerRewardRepositoryPort rewards) {
        this.rewards = rewards;
    }

    @QueryHandler
    public PlayerRewards handle(RewardQuery.GetRewardsQuery query) {
        return rewards.find(query.playerId()).orElseGet(() -> PlayerRewards.initial(query.playerId()));
    }
}
