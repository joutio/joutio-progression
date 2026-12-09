package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.GameRewardJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.GameRewardKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameRewardJpaRepository extends JpaRepository<GameRewardJpaEntity, GameRewardKey> {

    List<GameRewardJpaEntity> findByPlayerIdAndGameIdIn(String playerId, List<String> gameIds);

    void deleteByPlayerId(String playerId);
}
