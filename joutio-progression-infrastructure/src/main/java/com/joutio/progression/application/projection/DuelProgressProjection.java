package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.query.DuelProgress;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model de la progression en duel, poussé entier à sa requête. */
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
    public void on(DuelProgressEvent event, @SequenceNumber long sequence) {
        DuelProgress current = duels.find(event.playerId())
                .orElseGet(() -> DuelProgress.initial(event.playerId()));
        DuelProgress next = current.apply(event, sequence);
        duels.save(next);
        emitter.emit(ProgressionQuery.GetDuelProgressQuery.class,
                query -> query.playerId().equals(event.playerId()),
                next);
    }
}
