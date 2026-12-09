package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.PlayerRewardsEvent;
import com.joutio.progression.domain.query.RewardQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Les récompenses débloquées, tirées des badges acquis ({@code RewardRules}) ; une récompense ne se débloque qu'une
 * fois et ne se perd pas. La version est celle de la ligne ; chaque changement est émis à sa requête.
 */
@Component
@ProcessingGroup("player-rewards-projection")
public class PlayerRewardsProjection {

    private final PlayerRewardRepositoryPort rewards;
    private final QueryUpdateEmitter emitter;

    public PlayerRewardsProjection(PlayerRewardRepositoryPort rewards, QueryUpdateEmitter emitter) {
        this.rewards = rewards;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressEvent.BadgeEarnedEvent event, @Timestamp Instant at) {
        PlayerRewards current = rewards.find(event.playerId())
                .orElseGet(() -> PlayerRewards.initial(event.playerId()));
        Optional<PlayerRewards> updated = current.afterBadge(event.badge(), event.earnedAt());
        if (updated.isEmpty()) {
            return;
        }
        PlayerRewards next = updated.get();
        rewards.save(next);
        EventEnvelope envelope = EventEnvelope.of(
                event.playerId().value(),
                next.version(),
                at,
                new PlayerRewardsEvent.PlayerRewardsUpdatedEvent(next));
        emitter.emit(RewardQuery.GetRewardsQuery.class,
                query -> query.playerId().equals(event.playerId()),
                envelope);
    }

    @ResetHandler
    @Transactional
    public void reset() {
        rewards.deleteAll();
    }
}
