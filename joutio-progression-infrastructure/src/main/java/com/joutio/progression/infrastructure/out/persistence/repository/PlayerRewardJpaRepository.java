package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.PlayerRewardJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.PlayerRewardKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlayerRewardJpaRepository extends JpaRepository<PlayerRewardJpaEntity, PlayerRewardKey> {

    List<PlayerRewardJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
