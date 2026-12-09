package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.MasteryTier;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/** Clé composite. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TitleUnlockKey implements Serializable {

    private String playerId;
    private String topicId;
    private MasteryTier tier;
}
