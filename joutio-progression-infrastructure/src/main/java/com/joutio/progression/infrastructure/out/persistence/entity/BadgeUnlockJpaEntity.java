package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.Badge;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

/** Un badge obtenu. */
@Getter
@Setter
@Entity
@Table(name = "badge_unlock")
@IdClass(BadgeUnlockKey.class)
public class BadgeUnlockJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "badge", nullable = false)
    private Badge badge;

    @Column(name = "earned_at", nullable = false)
    private Instant earnedAt;

    @Column(name = "game_id")
    private String gameId;
}
