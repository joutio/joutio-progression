package com.joutio.progression.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetTopicProgressQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model de la progression par sujet ({@code topic_progress}) : le record {@link TopicProgress} à la séquence de
 * l'événement, puis l'événement émis à {@link GetTopicProgressQuery} (clé {@code joueur:sujet}).
 */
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
        topics.save(event.progress().at(event.userId(), event.topicId(), sequence));
        String key = GetTopicProgressQuery.key(event.userId(), event.topicId());
        emitter.emit(GetTopicProgressQuery.class, query -> query.key().equals(key),
                EventEnvelope.of(key, sequence, at, event));
    }
}
