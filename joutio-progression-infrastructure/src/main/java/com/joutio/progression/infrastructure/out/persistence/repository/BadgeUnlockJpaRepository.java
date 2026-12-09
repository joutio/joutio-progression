package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.BadgeUnlockJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeUnlockKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BadgeUnlockJpaRepository extends JpaRepository<BadgeUnlockJpaEntity, BadgeUnlockKey> {

    List<BadgeUnlockJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
