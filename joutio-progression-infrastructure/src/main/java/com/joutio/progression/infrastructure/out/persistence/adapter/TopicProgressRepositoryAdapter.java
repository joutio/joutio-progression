package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.query.TopicProgress;
import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressKey;
import com.joutio.progression.infrastructure.out.persistence.repository.TopicProgressJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/** Read model de la progression par sujet. */
@Component
@SecondaryAdapter
public class TopicProgressRepositoryAdapter implements TopicProgressRepositoryPort {

    private final TopicProgressJpaRepository topics;

    public TopicProgressRepositoryAdapter(TopicProgressJpaRepository topics) {
        this.topics = topics;
    }

    @Override
    @Transactional
    public void save(TopicProgress progress) {
        TopicProgressJpaEntity entity = new TopicProgressJpaEntity();
        entity.setPlayerId(progress.playerId().value());
        entity.setTopicId(progress.topicId().value());
        entity.setXp(progress.xp().value());
        entity.setGames(progress.games());
        entity.setVersion(progress.version());
        topics.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TopicProgress> find(PlayerIdentifier playerId, TopicIdentifier topicId) {
        return topics.findById(new TopicProgressKey(playerId.value(), topicId.value()))
                .map(TopicProgressRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopicProgress> findAll(PlayerIdentifier playerId) {
        return topics.findByPlayerId(playerId.value()).stream()
                .map(TopicProgressRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        topics.deleteByPlayerId(playerId.value());
    }

    private static TopicProgress toDomain(TopicProgressJpaEntity entity) {
        return new TopicProgress(
                new PlayerIdentifier(entity.getPlayerId()),
                new TopicIdentifier(entity.getTopicId()),
                new Xp(entity.getXp()),
                entity.getGames(),
                entity.getVersion());
    }
}
