package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetBadgeProgressQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model des compteurs et badges ({@code badge_progress}) : le record {@link BadgeProgress} à la séquence de
 * l'événement, puis l'événement émis à {@link GetBadgeProgressQuery}, badge acquis compris.
 */
@Component
@ProcessingGroup("badge-progress-projection")
public class BadgeProgressProjection {

    private final BadgeProgressRepositoryPort badges;
    private final QueryUpdateEmitter emitter;

    public BadgeProgressProjection(BadgeProgressRepositoryPort badges, QueryUpdateEmitter emitter) {
        this.badges = badges;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        badges.save(event.progress().at(event.userId(), sequence));
        emitter.emit(GetBadgeProgressQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
