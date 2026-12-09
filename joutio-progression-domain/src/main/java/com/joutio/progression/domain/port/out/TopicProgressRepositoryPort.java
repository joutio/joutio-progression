package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.query.TopicProgress;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import java.util.List;
import java.util.Optional;

/** Read model de la progression par sujet. */
@SecondaryPort
public interface TopicProgressRepositoryPort {

    void save(TopicProgress progress);

    Optional<TopicProgress> find(PlayerIdentifier playerId, TopicIdentifier topicId);

    List<TopicProgress> findAll(PlayerIdentifier playerId);

    void delete(PlayerIdentifier playerId);
}
