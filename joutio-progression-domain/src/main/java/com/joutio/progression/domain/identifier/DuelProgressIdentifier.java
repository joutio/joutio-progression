package com.joutio.progression.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant de la progression en duel d'un joueur ({@code duel-progress:<joueur>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record DuelProgressIdentifier(String value) implements Identifier {

    public DuelProgressIdentifier {
        IdentifierProblems.requireValue(value, DuelProgressIdentifier.class);
    }

    public static DuelProgressIdentifier of(PlayerIdentifier playerId) {
        return new DuelProgressIdentifier("duel-progress:" + playerId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
