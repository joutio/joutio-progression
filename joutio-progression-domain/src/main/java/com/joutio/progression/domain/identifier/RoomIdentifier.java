package com.joutio.progression.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;

/** Identifiant d'une salle de matchmaking (défi abouti). Jamais nul ni vide ; sérialisé comme sa valeur. */
public record RoomIdentifier(String value) implements Identifier {

    public RoomIdentifier {
        IdentifierProblems.requireValue(value, RoomIdentifier.class);
    }

    @Override
    public String toString() {
        return value;
    }
}
