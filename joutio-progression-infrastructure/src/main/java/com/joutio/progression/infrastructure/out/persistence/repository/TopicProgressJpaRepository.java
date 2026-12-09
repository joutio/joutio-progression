package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TopicProgressJpaRepository extends JpaRepository<TopicProgressJpaEntity, TopicProgressKey> {

    List<TopicProgressJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
