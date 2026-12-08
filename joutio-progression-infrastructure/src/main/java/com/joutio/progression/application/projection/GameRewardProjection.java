package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.GameRewardEvent;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model des récompenses de partie ({@code game_reward}) : le record {@link GameReward} à la séquence de
 * l'événement, puis l'événement émis à {@link GetGameRewardQuery} (clé {@code joueur:partie}). Lu aussi par
 * l'historique ({@code GetGamesXpQuery}).
 */
@Component
@ProcessingGroup("game-reward-projection")
public class GameRewardProjection {

    private final GameRewardRepositoryPort gameRewards;
    private final QueryUpdateEmitter emitter;

    public GameRewardProjection(GameRewardRepositoryPort gameRewards, QueryUpdateEmitter emitter) {
        this.gameRewards = gameRewards;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(GameRewardEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        gameRewards.save(event.reward().at(sequence));
        String key = GetGameRewardQuery.key(event.userId(), event.gameId());
        emitter.emit(GetGameRewardQuery.class, query -> query.key().equals(key),
                EventEnvelope.of(key, sequence, at, event));
    }
}
