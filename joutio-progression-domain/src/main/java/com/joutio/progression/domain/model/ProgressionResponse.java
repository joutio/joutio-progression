package com.joutio.progression.domain.model;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * La progression publique d'un joueur en ressource ({@link com.joutio.progression.domain.query.ProgressionQuery.GetPlayerProgressionQuery}) :
 * Elo, badges et bilan des duels humains. Émise entière à chaque écriture.
 *
 * @param version compteur de la ressource : elle mêle la progression en duel et les badges du joueur
 */
public record ProgressionResponse(
        String userId,
        int rating,
        int peakRating,
        int ratedGames,
        List<BadgeResponse> badges,
        int gamesPlayed,
        int wins,
        int losses,
        int draws,
        int bestScore,
        int currentWinStreak,
        int bestWinStreak,
        long version
) {

    /** Un badge acquis : code, libellé, famille et palier. */
    public record BadgeResponse(String code, String label, String family, String tier) {

        public static BadgeResponse of(Badge badge) {
            return new BadgeResponse(badge.name(), badge.label(), badge.family().name(), badge.tier().name());
        }
    }

    public static ProgressionResponse of(String userId, DuelProgress duel, Set<Badge> badges, long version) {
        return new ProgressionResponse(
                userId,
                duel.rating(),
                duel.peakRating(),
                duel.ratedGames(),
                badges.stream().sorted(Comparator.comparing(Enum::name)).map(BadgeResponse::of).toList(),
                duel.duels(),
                duel.wins(),
                duel.losses(),
                duel.draws(),
                duel.bestScore(),
                duel.currentWinStreak(),
                duel.bestWinStreak(),
                version);
    }
}
