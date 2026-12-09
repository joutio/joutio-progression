package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.ValueObject;

/** Les victoires consécutives d'un joueur, tous sujets confondus : la série en cours et la meilleure. */
public record WinStreak(int current, int best) implements ValueObject {

    public static WinStreak none() {
        return new WinStreak(0, 0);
    }

    /** Une victoire prolonge la série ; un nul ou une défaite la remet à zéro. */
    public WinStreak after(DuelOutcome outcome) {
        if (!outcome.won()) {
            return new WinStreak(0, best);
        }
        int next = current + 1;
        return new WinStreak(next, Math.max(best, next));
    }
}
