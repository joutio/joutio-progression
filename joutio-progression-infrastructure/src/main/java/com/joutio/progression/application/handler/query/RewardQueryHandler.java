package com.joutio.progression.application.handler.query;

import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardsResponse;
import com.joutio.progression.domain.query.RewardQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;


/** Handler Axon des récompenses persistées. */
@Component
public class RewardQueryHandler {

    private final PlayerLiveViews liveViews;

    public RewardQueryHandler(PlayerLiveViews liveViews) {
        this.liveViews = liveViews;
    }

    @QueryHandler
    public PlayerRewards handle(RewardQuery.GetPlayerRewardsQuery query) {
        return liveViews.rewards(query.userId());
    }

    /** Les récompenses en ressource ; leurs déblocages viennent de {@link PlayerLiveViews}. */
    @QueryHandler
    public RewardsResponse handle(RewardQuery.GetRewardsQuery query) {
        return liveViews.rewardsResource(query.userId());
    }
}
