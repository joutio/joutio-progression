package com.joutio.progression.infrastructure.out.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/** Clé composite. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TopicProgressKey implements Serializable {

    private String playerId;
    private String topicId;
}
