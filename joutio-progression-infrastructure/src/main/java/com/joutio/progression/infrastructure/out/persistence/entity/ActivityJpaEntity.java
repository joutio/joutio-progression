package com.joutio.progression.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/** La série de jours joués. */
@Getter
@Setter
@Entity
@Table(name = "progression_activity")
public class ActivityJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak;

    @Column(name = "longest_streak", nullable = false)
    private int longestStreak;

    @Column(name = "last_active_date")
    private LocalDate lastActiveDate;
}
