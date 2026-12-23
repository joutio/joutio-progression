package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface TitleUnlockJpaRepository extends JpaRepository<TitleUnlockJpaEntity, TitleUnlockKey>,
        JpaSpecificationExecutor<TitleUnlockJpaEntity> {

    List<TitleUnlockJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
