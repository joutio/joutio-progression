package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.query.DuelProgress;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/** Read model de la progression en duel, puis ses faits émis à sa requête. */
@Component
@ProcessingGroup("duel-progress-projection")
public class DuelProgressProjection {

    private final DuelProgressRepositoryPort duels;
    private final QueryUpdateEmitter emitter;

    public DuelProgressProjection(DuelProgressRepositoryPort duels, QueryUpdateEmitter emitter) {
        this.duels = duels;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(DuelProgressEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        DuelProgress current = duels.find(event.playerId())
                .orElseGet(() -> DuelProgress.initial(event.playerId()));
        duels.save(current.apply(event, sequence));
        String key = event.playerId().value();
        EventEnvelope envelope = EventEnvelope.of(key, sequence, at, event);
        emitter.emit(ProgressionQuery.GetDuelProgressQuery.class, query -> query.playerId().equals(event.playerId()), envelope);
    }
}
