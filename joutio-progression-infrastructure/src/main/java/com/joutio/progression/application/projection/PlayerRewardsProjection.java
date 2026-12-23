package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.query.PlayerRewards;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Les récompenses débloquées, tirées des badges acquis ({@code RewardRules}) ; une récompense ne se débloque qu'une
 * fois et ne se perd pas. La version est celle de la ligne.
 */
@Component
@ProcessingGroup("player-rewards-projection")
public class PlayerRewardsProjection {

    private final PlayerRewardRepositoryPort rewards;

    public PlayerRewardsProjection(PlayerRewardRepositoryPort rewards) {
        this.rewards = rewards;
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressEvent.BadgeEarnedEvent event) {
        PlayerRewards current = rewards.find(event.playerId())
                .orElseGet(() -> PlayerRewards.initial(event.playerId()));
        Optional<PlayerRewards> updated = current.afterBadge(event.badge(), event.earnedAt());
        if (updated.isEmpty()) {
            return;
        }
        rewards.save(updated.get());
    }

    @ResetHandler
    @Transactional
    public void reset() {
        rewards.deleteAll();
    }
}
