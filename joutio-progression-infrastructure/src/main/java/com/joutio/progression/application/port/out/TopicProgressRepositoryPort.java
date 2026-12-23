package com.joutio.progression.application.port.out;

import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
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

    /** Les sujets joués du joueur, triés et paginés par {@code request} ; les plus joués d'abord par défaut. */
    SearchResponse<TopicProgress> search(PlayerIdentifier playerId, SearchRequest request);

    void delete(PlayerIdentifier playerId);
}
