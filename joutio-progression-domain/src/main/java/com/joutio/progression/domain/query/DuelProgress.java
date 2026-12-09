package com.joutio.progression.domain.query;

import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.WinStreak;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * Ce qu'un joueur gagne en duel contre des humains ({@code GetDuelProgressQuery}), construit par la projection depuis
 * ses faits.
 *
 * @param rating     Elo courant
 * @param peakRating meilleur Elo atteint
 * @param ratedGames duels qui ont fait évoluer l'Elo (hors plafond anti-farm)
 * @param bestScore  meilleur score d'un duel
 * @param version    séquence du dernier fait appliqué (-1 : aucun duel)
 */
@QueryModel
public record DuelProgress(
        PlayerIdentifier playerId,
        EloRating rating,
        EloRating peakRating,
        int ratedGames,
        int wins,
        int draws,
        int losses,
        WinStreak winStreak,
        GameScore bestScore,
        long version
) {

    public static DuelProgress initial(PlayerIdentifier playerId) {
        return new DuelProgress(
                playerId,
                EloRating.initial(),
                EloRating.initial(),
                0,
                0,
                0,
                0,
                WinStreak.none(),
                GameScore.none(),
                -1);
    }

    public DuelProgress apply(DuelProgressEvent event, long sequence) {
        return switch (event) {
            case DuelProgressEvent.DuelRecordedEvent recorded -> after(recorded, sequence);
        };
    }

    private DuelProgress after(DuelProgressEvent.DuelRecordedEvent duel, long sequence) {
        EloRating ratingAfter = duel.ratingAfter();
        int rated = ratedGames;
        if (duel.rated()) {
            rated = ratedGames + 1;
        }
        int newWins = wins;
        int newDraws = draws;
        int newLosses = losses;
        switch (duel.outcome()) {
            case WIN -> newWins = wins + 1;
            case DRAW -> newDraws = draws + 1;
            case LOSS -> newLosses = losses + 1;
        }
        return new DuelProgress(
                playerId,
                ratingAfter,
                peakRating.best(ratingAfter),
                rated,
                newWins,
                newDraws,
                newLosses,
                winStreak.after(duel.outcome()),
                bestScore.best(duel.score()),
                sequence);
    }
}
