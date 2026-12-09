package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayGameJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayGameKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;

public interface ActivityDayGameJpaRepository extends JpaRepository<ActivityDayGameJpaEntity, ActivityDayGameKey> {

    int countByPlayerIdAndActivityDate(String playerId, LocalDate activityDate);

    void deleteByPlayerId(String playerId);
}
