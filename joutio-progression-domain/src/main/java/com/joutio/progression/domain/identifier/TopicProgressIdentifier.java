package com.joutio.progression.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant de la progression d'un joueur dans un sujet ({@code topic-progress:<joueur>:<sujet>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record TopicProgressIdentifier(String value) implements Identifier {

    public TopicProgressIdentifier {
        IdentifierProblems.requireValue(value, TopicProgressIdentifier.class);
    }

    public static TopicProgressIdentifier of(PlayerIdentifier playerId, TopicIdentifier topicId) {
        return new TopicProgressIdentifier("topic-progress:" + playerId.value() + ":" + topicId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
