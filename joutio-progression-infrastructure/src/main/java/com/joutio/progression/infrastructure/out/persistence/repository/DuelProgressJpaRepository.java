package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.DuelProgressJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DuelProgressJpaRepository extends JpaRepository<DuelProgressJpaEntity, String> {}
