package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.query.TopicProgress;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model de la progression par sujet (clé {@code joueur:sujet}). */
@Component
@ProcessingGroup("topic-progress-projection")
public class TopicProgressProjection {

    private final TopicProgressRepositoryPort topics;

    public TopicProgressProjection(TopicProgressRepositoryPort topics) {
        this.topics = topics;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressEvent event, @SequenceNumber long sequence) {
        TopicProgress current = topics.find(event.playerId(), event.topicId())
                .orElseGet(() -> TopicProgress.initial(event.playerId(), event.topicId()));
        topics.save(current.apply(event, sequence));
    }
}
