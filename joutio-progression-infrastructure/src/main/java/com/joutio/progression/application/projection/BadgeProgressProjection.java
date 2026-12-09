package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.query.BadgeProgress;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/** Read model des compteurs et badges, puis leurs faits émis à sa requête. */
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
        BadgeProgress current = badges.find(event.playerId())
                .orElseGet(() -> BadgeProgress.initial(event.playerId()));
        badges.save(current.apply(event, sequence));
        String key = event.playerId().value();
        EventEnvelope envelope = EventEnvelope.of(key, sequence, at, event);
        emitter.emit(ProgressionQuery.GetBadgeProgressQuery.class, query -> query.playerId().equals(event.playerId()), envelope);
    }
}
