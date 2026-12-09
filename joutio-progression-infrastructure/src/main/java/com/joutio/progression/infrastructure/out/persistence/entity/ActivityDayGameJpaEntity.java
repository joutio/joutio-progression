package com.joutio.progression.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/** Parties comptées par jour (idempotence du compteur). */
@Getter
@Setter
@Entity
@Table(name = "progression_activity_day_game")
@IdClass(ActivityDayGameKey.class)
public class ActivityDayGameJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Id
    @Column(name = "game_id", nullable = false)
    private String gameId;
}
