package com.joutio.progression.infrastructure.out.persistence.repository;

import com.joutio.progression.infrastructure.out.persistence.entity.ActivityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityJpaRepository extends JpaRepository<ActivityJpaEntity, String> {}
