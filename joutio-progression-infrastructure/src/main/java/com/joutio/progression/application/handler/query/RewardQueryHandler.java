package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.RewardQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Les récompenses débloquées, telles que la projection les stocke ; leurs événements émis par la projection. */
@Component
public class RewardQueryHandler {

    private final PlayerRewardRepositoryPort rewards;

    public RewardQueryHandler(PlayerRewardRepositoryPort rewards) {
        this.rewards = rewards;
    }

    /** Aucune récompense : liste vide à la version -1. */
    @QueryHandler
    public PlayerRewards handle(RewardQuery.GetRewardsQuery query) {
        return rewards.find(query.userId()).orElseGet(() -> PlayerRewards.empty(query.userId()));
    }
}
