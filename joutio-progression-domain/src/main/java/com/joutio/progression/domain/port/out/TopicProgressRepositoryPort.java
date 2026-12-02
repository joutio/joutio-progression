package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.model.TopicProgressResponse;

import java.util.List;
import java.util.Optional;

/** Port sortant - read model de la progression par sujet ({@code topic_progress}). */
public interface TopicProgressRepositoryPort {

    void save(TopicProgressResponse progress);

    Optional<TopicProgressResponse> find(String userId, String topicId);

    /** Sujets joués par le joueur. */
    List<TopicProgress> findAll(String userId);
}
