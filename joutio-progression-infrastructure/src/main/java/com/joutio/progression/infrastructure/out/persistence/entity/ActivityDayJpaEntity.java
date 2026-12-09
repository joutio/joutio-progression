package com.joutio.progression.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/** Parties jouées un jour donné. */
@Getter
@Setter
@Entity
@Table(name = "progression_activity_day")
@IdClass(ActivityDayKey.class)
public class ActivityDayJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Column(name = "games_count", nullable = false)
    private int gamesCount;
}
