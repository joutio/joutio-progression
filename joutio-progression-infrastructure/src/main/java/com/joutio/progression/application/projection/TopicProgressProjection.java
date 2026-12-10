package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TopicProgress;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model de la progression par sujet, poussé entier à sa requête (clé {@code joueur:sujet}). */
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
    public void on(TopicProgressEvent event, @SequenceNumber long sequence) {
        TopicProgress current = topics.find(event.playerId(), event.topicId())
                .orElseGet(() -> TopicProgress.initial(event.playerId(), event.topicId()));
        TopicProgress next = current.apply(event, sequence);
        topics.save(next);
        emitter.emit(ProgressionQuery.GetTopicProgressQuery.class,
                query -> query.playerId().equals(event.playerId()) && query.topicId().equals(event.topicId()),
                next);
    }
}
