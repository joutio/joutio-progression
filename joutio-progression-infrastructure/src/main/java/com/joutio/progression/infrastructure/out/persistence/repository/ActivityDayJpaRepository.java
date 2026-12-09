package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ActivityDayJpaRepository extends JpaRepository<ActivityDayJpaEntity, ActivityDayKey> {

    List<ActivityDayJpaEntity> findByPlayerIdAndActivityDateBetweenOrderByActivityDateAsc(String playerId,
                                                                                        LocalDate from,
                                                                                        LocalDate to);

    void deleteByPlayerId(String playerId);
}
