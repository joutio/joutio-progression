package com.joutio.progression.application.projection;

import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.event.RewardProgressEvent.RewardGrantedEvent;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model des récompenses ({@code player_reward}), puis la ressource {@code rewards} émise. */
@Component
@ProcessingGroup("reward-progress-projection")
public class RewardProgressProjection {

    private final PlayerRewardRepositoryPort rewards;
    private final PlayerLiveViews liveViews;

    public RewardProgressProjection(PlayerRewardRepositoryPort rewards, PlayerLiveViews liveViews) {
        this.rewards = rewards;
        this.liveViews = liveViews;
    }

    @EventHandler
    @Transactional
    public void on(RewardGrantedEvent event) {
        rewards.grant(event.userId(), event.rewardCode(), event.source(), event.unlockedAt());
        liveViews.rewardsChanged(event.userId());
    }
}
