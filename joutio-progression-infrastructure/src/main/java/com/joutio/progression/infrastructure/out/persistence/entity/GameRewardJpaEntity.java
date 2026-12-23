package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.MasteryTier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.List;

/** Read model de la récompense d'un duel, par joueur. */
@Getter
@Setter
@Entity
@Table(name = "game_reward")
@IdClass(GameRewardKey.class)
public class GameRewardJpaEntity {

    @Id
    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "xp", nullable = false)
    private int xp;

    @Column(name = "victory_bonus", nullable = false)
    private int victoryBonus;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "rating_change", nullable = false)
    private int ratingChange;

    @Column(name = "rated", nullable = false)
    private boolean rated;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "badges", nullable = false)
    private List<Badge> badges;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "mastery_tiers", nullable = false)
    private List<MasteryTier> masteryTiers;

    @Column(name = "streak_day")
    private Integer streakDay;

    @Column(name = "version", nullable = false)
    private long version;
}
