package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.BadgeProgressJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgeProgressJpaRepository extends JpaRepository<BadgeProgressJpaEntity, String> {}
