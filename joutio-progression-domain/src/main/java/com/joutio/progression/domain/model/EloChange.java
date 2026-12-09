package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.ValueObject;

/** La variation d'Elo d'un duel, nulle quand il n'est pas classé. */
public record EloChange(int value) implements ValueObject {

    public static EloChange none() {
        return new EloChange(0);
    }
}
