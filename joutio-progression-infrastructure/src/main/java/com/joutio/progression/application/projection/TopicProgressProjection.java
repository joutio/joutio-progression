package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TopicProgress;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/** Read model de la progression par sujet, puis ses faits émis à sa requête (clé {@code joueur:sujet}). */
@Component
@ProcessingGroup("topic-progress-projection")
public class TopicProgressProjection {

    private final TopicProgressRepositoryPort topics;
    private final QueryUpdateEmitter emitter;

    public TopicProgressProjection(TopicProgressRepositoryPort topics, QueryUpdateEmitter emitter) {
        this.topics = topics;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        TopicProgress current = topics.find(event.playerId(), event.topicId())
                .orElseGet(() -> TopicProgress.initial(event.playerId(), event.topicId()));
        topics.save(current.apply(event, sequence));
        String key = event.playerId().value() + ":" + event.topicId().value();
        EventEnvelope envelope = EventEnvelope.of(key, sequence, at, event);
        emitter.emit(ProgressionQuery.GetTopicProgressQuery.class, query -> query.playerId().equals(event.playerId()) && query.topicId().equals(event.topicId()), envelope);
    }
}
