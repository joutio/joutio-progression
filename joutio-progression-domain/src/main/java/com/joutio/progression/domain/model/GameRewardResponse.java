package com.joutio.progression.domain.model;

import com.joutio.progression.domain.model.ProgressionResponse.BadgeResponse;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Récompense d'un duel vue par l'un de ses joueurs ({@link com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery}),
 * émise entière à chaque écriture qui la change : XP de l'un ou l'autre joueur, Elo, badge débloqué par la partie.
 *
 * @param victoryBonus     XP au-delà du score de la partie (0 pour un entraînement)
 * @param rating           Elo du lecteur après la partie (Elo courant pour un entraînement)
 * @param opponentRating   Elo de l'adversaire après la partie, {@code null} tant qu'il n'est pas compté ou pour un
 *                         entraînement
 * @param opponentEloDelta variation d'Elo de l'adversaire, 0 tant qu'il n'est pas compté
 * @param topicXp          XP du lecteur dans le sujet de la partie ; le client en tire le palier de maîtrise
 * @param peakRating       meilleur Elo du lecteur
 * @param ratedGames       duels classés cumulés du lecteur
 * @param badges           badges débloqués par la partie, dans l'ordre d'obtention
 * @param version          nombre d'écritures de la récompense de cette partie
 */
public record GameRewardResponse(
        String gameId,
        String userId,
        int xp,
        int victoryBonus,
        @Nullable Integer rating,
        int eloDelta,
        boolean rated,
        @Nullable Integer opponentRating,
        int opponentEloDelta,
        boolean opponentRated,
        int topicXp,
        int peakRating,
        int ratedGames,
        List<BadgeResponse> badges,
        long version
) {

    public static GameRewardResponse of(GameReward player, @Nullable GameReward opponent, DuelProgress duel,
                                        List<Badge> badges, long version) {
        return new GameRewardResponse(
                player.gameId(),
                player.userId(),
                player.xp(),
                player.botGame() ? 0 : Math.max(0, player.xp() - player.gameScore()),
                player.rating() != null ? player.rating() : duel.rating(),
                player.ratingDelta(),
                player.rated(),
                opponent == null ? null : opponent.rating(),
                opponent == null ? 0 : opponent.ratingDelta(),
                opponent != null && opponent.rated(),
                player.topicXp(),
                duel.peakRating(),
                duel.ratedGames(),
                badges.stream().map(BadgeResponse::of).toList(),
                version);
    }
}
