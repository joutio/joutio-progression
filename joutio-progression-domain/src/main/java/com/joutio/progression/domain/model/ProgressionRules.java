package com.joutio.progression.domain.model;

/**
 * Constantes de l'XP. L'XP est une métrique par sujet, gagnée dans les duels entre humains : elle porte les paliers de
 * maîtrise ({@link MasteryTier}) et les titres. Un entraînement contre le bot ne fait rien progresser : il n'atteint
 * pas le domaine.
 */
public final class ProgressionRules {

    /** Bonus d'XP d'une victoire. */
    public static final int WIN_BONUS = 50;

    private ProgressionRules() {
    }
}
