package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.Identifier;
import org.jmolecules.ddd.types.ValueObject;
import java.util.HashSet;
import java.util.Set;

/** Les faits déjà comptés par un agrégat, par leur identifiant (partie, suiveur, salle) : chacun ne compte qu'une fois. */
public record CountedOnce<I extends Identifier>(Set<I> identifiers) implements ValueObject {

    public CountedOnce {
        identifiers = Set.copyOf(identifiers);
    }

    public static <I extends Identifier> CountedOnce<I> none() {
        return new CountedOnce<>(Set.of());
    }

    /** Rien n'est encore compté. */
    public boolean empty() {
        return identifiers.isEmpty();
    }

    public boolean contains(I identifier) {
        return identifiers.contains(identifier);
    }

    public CountedOnce<I> with(I identifier) {
        Set<I> updated = new HashSet<>(identifiers);
        updated.add(identifier);
        return new CountedOnce<>(updated);
    }
}
