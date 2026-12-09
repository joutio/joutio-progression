package com.joutio.progression.domain.model;

/** L'issue d'un duel pour un joueur. */
public enum DuelOutcome {
    WIN,
    DRAW,
    LOSS;

    /** Score Elo du duel : 1, ½ ou 0. */
    public double eloScore() {
        return switch (this) {
            case WIN -> 1.0;
            case DRAW -> 0.5;
            case LOSS -> 0.0;
        };
    }

    public boolean won() {
        return this == WIN;
    }
}
