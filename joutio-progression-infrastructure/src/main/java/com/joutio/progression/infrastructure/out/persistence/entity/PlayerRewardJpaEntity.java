package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.RewardCode;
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

/** Une récompense débloquée. */
@Getter
@Setter
@Entity
@Table(name = "player_reward")
@IdClass(PlayerRewardKey.class)
public class PlayerRewardJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "reward_code", nullable = false)
    private RewardCode rewardCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "badge", nullable = false)
    private Badge badge;

    @Column(name = "unlocked_at", nullable = false)
    private Instant unlockedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
