package com.joutio.progression.domain.model;

/** Issue d'un duel pour un joueur. */
public enum DuelOutcome {
    WIN,
    DRAW,
    LOSS;

    public static DuelOutcome of(boolean won, boolean draw) {
        return draw ? DRAW : won ? WIN : LOSS;
    }

    /** Score Elo du duel : 1, ½ ou 0. */
    public double eloScore() {
        return switch (this) {
            case WIN -> 1.0;
            case DRAW -> 0.5;
            case LOSS -> 0.0;
        };
    }
}
