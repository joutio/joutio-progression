package com.joutio.progression.infrastructure.out.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDate;

/** Clé composite. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ActivityDayKey implements Serializable {

    private String playerId;
    private LocalDate activityDate;
}
