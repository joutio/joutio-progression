package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface TopicProgressJpaRepository extends JpaRepository<TopicProgressJpaEntity, TopicProgressKey>,
        JpaSpecificationExecutor<TopicProgressJpaEntity> {

    List<TopicProgressJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
