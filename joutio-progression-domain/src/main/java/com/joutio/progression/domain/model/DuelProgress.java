package com.joutio.progression.domain.model;

/**
 * Ce qu'un joueur gagne en duel contre un humain : l'état de {@code DuelProgressAggregate}, porté entier par chacun de
 * ses événements.
 *
 * @param rating     Elo courant
 * @param peakRating meilleur Elo atteint
 * @param ratedGames duels qui ont fait évoluer l'Elo (hors plafond anti-farm)
 * @param bestScore  meilleur score d'un duel humain
 */
public record DuelProgress(
        int rating,
        int peakRating,
        int ratedGames,
        int wins,
        int draws,
        int losses,
        int currentWinStreak,
        int bestWinStreak,
        int bestScore
) {

    /** Un joueur qui n'a encore joué aucun duel humain. */
    public static DuelProgress initial() {
        return new DuelProgress(EloRules.INITIAL_RATING, EloRules.INITIAL_RATING, 0, 0, 0, 0, 0, 0, 0);
    }

    public int duels() {
        return wins + draws + losses;
    }

    /** Le bilan après un duel ; {@code newRating} est l'Elo calculé, ou l'Elo courant si le duel n'est pas classé. */
    public DuelProgress after(DuelOutcome outcome, int gameScore, int newRating, boolean rated) {
        int winStreak = outcome == DuelOutcome.WIN ? currentWinStreak + 1 : 0;
        return new DuelProgress(
                newRating,
                Math.max(peakRating, newRating),
                ratedGames + (rated ? 1 : 0),
                wins + (outcome == DuelOutcome.WIN ? 1 : 0),
                draws + (outcome == DuelOutcome.DRAW ? 1 : 0),
                losses + (outcome == DuelOutcome.LOSS ? 1 : 0),
                winStreak,
                Math.max(bestWinStreak, winStreak),
                Math.max(bestScore, gameScore));
    }
}
