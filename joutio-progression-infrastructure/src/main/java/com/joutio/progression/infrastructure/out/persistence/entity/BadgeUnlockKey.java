package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.Badge;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/** Clé composite. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BadgeUnlockKey implements Serializable {

    private String playerId;
    private Badge badge;
}
