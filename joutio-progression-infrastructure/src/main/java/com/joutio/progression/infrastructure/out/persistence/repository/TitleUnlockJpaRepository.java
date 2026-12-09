package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TitleUnlockJpaRepository extends JpaRepository<TitleUnlockJpaEntity, TitleUnlockKey> {

    List<TitleUnlockJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
