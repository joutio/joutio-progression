package com.joutio.progression.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant des badges d'un joueur ({@code badge-progress:<joueur>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record BadgeProgressIdentifier(String value) implements Identifier {

    public BadgeProgressIdentifier {
        IdentifierProblems.requireValue(value, BadgeProgressIdentifier.class);
    }

    public static BadgeProgressIdentifier of(PlayerIdentifier playerId) {
        return new BadgeProgressIdentifier("badge-progress:" + playerId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
