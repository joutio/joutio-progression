package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.RewardProgressEvent.RewardGrantedEvent;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.RewardQuery.GetRewardsQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model des récompenses ({@code player_reward}) : une ligne par récompense, à la séquence de son événement,
 * puis l'événement émis à {@link GetRewardsQuery}.
 */
@Component
@ProcessingGroup("reward-progress-projection")
public class RewardProgressProjection {

    private final PlayerRewardRepositoryPort rewards;
    private final QueryUpdateEmitter emitter;

    public RewardProgressProjection(PlayerRewardRepositoryPort rewards, QueryUpdateEmitter emitter) {
        this.rewards = rewards;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(RewardGrantedEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        rewards.grant(event.userId(), event.rewardCode(), event.source(), event.unlockedAt(), sequence);
        emitter.emit(GetRewardsQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
