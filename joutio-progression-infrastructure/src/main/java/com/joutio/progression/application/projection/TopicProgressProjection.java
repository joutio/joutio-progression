package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.TopicProgressResponse;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetTopicProgressQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read model de la progression par sujet ({@code topic_progress}) : écrit tel que l'événement le porte, à la version
 * séquence + 1, puis émis entier à la ressource {@code topic-progress} au commit.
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
    public void on(TopicProgressChangedEvent event, @SequenceNumber long sequence) {
        TopicProgressResponse progress = new TopicProgressResponse(event.userId(), event.topicId(),
                event.progress().xp(), event.progress().games(), sequence + 1);
        topics.save(progress);
        String key = GetTopicProgressQuery.key(event.userId(), event.topicId());
        emitter.emit(GetTopicProgressQuery.class, query -> query.key().equals(key), progress);
    }
}
