package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetDuelProgressQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model de la progression en duel ({@code duel_progress}) : le record {@link DuelProgress} à la séquence de
 * l'événement, puis l'événement émis à {@link GetDuelProgressQuery}.
 */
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
        duels.save(event.progress().at(event.userId(), sequence));
        emitter.emit(GetDuelProgressQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
