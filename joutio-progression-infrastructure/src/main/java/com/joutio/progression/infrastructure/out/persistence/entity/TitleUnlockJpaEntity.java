package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.MasteryTier;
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

/** Un titre débloqué. */
@Getter
@Setter
@Entity
@Table(name = "title_unlock")
@IdClass(TitleUnlockKey.class)
public class TitleUnlockJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Column(name = "topic_id", nullable = false)
    private String topicId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false)
    private MasteryTier tier;

    @Column(name = "unlocked_at", nullable = false)
    private Instant unlockedAt;
}
