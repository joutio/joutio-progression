package com.joutio.progression.domain.model;

/**
 * Règles de progression **purement thématiques** : XP gagnée par partie.
 *
 * <p><b>XP</b> : {@code score du match + bonus de victoire} — un duel contre bot est un
 * <b>entraînement</b> et n'attribue aucune XP ({@link #xpFor(int, boolean, boolean)}). L'XP est
 * une métrique <b>par sujet</b> ; elle alimente les paliers de maîtrise et les titres thématiques.
 * Il n'existe plus d'XP globale ni de niveau de compte : l'Elo est la seule métrique au niveau
 * du joueur.</p>
 *
 * <p><b>Maîtrise par sujet</b> : échelle en {@link MasteryTier paliers}, sur l'XP cumulée
 * <i>dans le sujet</i> (cf. {@link MasteryTier#tierFor(int)}).</p>
 */
public final class ProgressionRules {

    /** Score maximal d'un duel (6 questions normales + 1 bonus) — cf. spec produit. */
    public static final int PERFECT_SCORE = 160;

    /** Bonus d'XP accordé pour une victoire. */
    public static final int WIN_BONUS = 50;

    private ProgressionRules() {
    }


    /**
     * XP gagnée à l'issue d'un duel.
     *
     * <p>Un duel contre bot est un <b>entraînement</b> : il n'attribue aucune XP — la
     * progression ne vient que des duels entre joueurs. Le duel reste projeté (badges, série de
     * jours joués, historique) mais son XP vaut 0, quel que soit le score.</p>
     *
     * @param matchScore score obtenu dans le duel
     * @param won        vrai si le joueur a gagné
     * @param botGame    vrai pour un entraînement contre bot (aucune XP)
     * @return XP (jamais négative)
     */
    public static int xpFor(int matchScore, boolean won, boolean botGame) {
        if (botGame) {
            return 0;
        }

        return Math.max(0, matchScore) + (won ? WIN_BONUS : 0);
    }
}
