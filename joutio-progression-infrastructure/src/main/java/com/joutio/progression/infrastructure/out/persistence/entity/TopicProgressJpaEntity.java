package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.microservice.core.domain.model.search.FieldType;
import com.joutio.microservice.core.domain.model.search.Searchable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Read model de la progression par sujet. */
@Getter
@Setter
@Entity
@Table(name = "topic_progress")
@IdClass(TopicProgressKey.class)
public class TopicProgressJpaEntity {

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "topic_id", nullable = false)
    private String topicId;

    @Searchable(type = FieldType.NUMBER)
    @Column(name = "xp", nullable = false)
    private int xp;

    @Searchable(type = FieldType.NUMBER)
    @Column(name = "games", nullable = false)
    private int games;

    @Column(name = "version", nullable = false)
    private long version;
}
