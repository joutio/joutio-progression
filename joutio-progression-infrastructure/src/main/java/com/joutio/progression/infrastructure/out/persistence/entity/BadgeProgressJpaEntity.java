package com.joutio.progression.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Read model des compteurs et badges, en JSON. */
@Getter
@Setter
@Entity
@Table(name = "badge_progress")
public class BadgeProgressJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "progress", nullable = false)
    private BadgeProgressJson progress;
}
