package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ce qu'une partie a rapporté à un joueur : l'état de {@code GameRewardAggregate}, porté entier par chacun de ses
 * événements et servi tel quel par la ressource {@code game-reward} (clé {@code <userId>:<gameId>}). Écrit par l'XP du
 * sujet, puis, pour un duel humain, par l'Elo et les badges débloqués par la partie, dans l'ordre où ils arrivent.
 *
 * @param xp           XP de la partie dans son sujet (0 pour un entraînement)
 * @param victoryBonus XP au-delà du score de la partie (0 pour un entraînement)
 * @param rating       Elo après la partie, {@code null} tant que le duel n'est pas compté, et pour un entraînement
 * @param eloDelta     variation d'Elo (0 si non classé)
 * @param rated        le duel a fait évoluer l'Elo (hors plafond anti-farm)
 * @param topicXp      XP du joueur dans le sujet après la partie ; le client en tire le palier de maîtrise
 * @param peakRating   meilleur Elo après la partie, {@code null} tant que le duel n'est pas compté
 * @param ratedGames   duels classés cumulés après la partie
 * @param badges       badges débloqués par la partie, dans l'ordre d'obtention
 * @param version      séquence du dernier événement de l'agrégat
 */
public record GameReward(
        String gameId,
        String userId,
        int xp,
        int victoryBonus,
        @Nullable Integer rating,
        int eloDelta,
        boolean rated,
        int topicXp,
        @Nullable Integer peakRating,
        int ratedGames,
        List<Badge> badges,
        long version
) {

    public GameReward {
        badges = badges == null ? List.of() : List.copyOf(badges);
    }

    /** Une partie dont rien n'est encore compté. */
    public static GameReward empty(String userId, String gameId) {
        return new GameReward(gameId, userId, 0, 0, null, 0, false, 0, null, 0, List.of(), -1);
    }

    /** L'XP de la partie et celle du sujet après elle. */
    public GameReward withXp(int xp, int victoryBonus, int topicXp) {
        return new GameReward(gameId, userId, xp, victoryBonus, rating, eloDelta, rated, topicXp, peakRating,
                ratedGames, badges, version);
    }

    /** Le duel compté : Elo après la partie, variation, classé ou non, meilleur Elo et duels classés. */
    public GameReward withDuel(int rating, int eloDelta, boolean rated, int peakRating, int ratedGames) {
        return new GameReward(gameId, userId, xp, victoryBonus, rating, eloDelta, rated, topicXp, peakRating,
                ratedGames, badges, version);
    }

    /** Un badge débloqué par la partie, ajouté à la suite. */
    public GameReward withBadge(Badge badge) {
        List<Badge> all = new ArrayList<>(badges);
        all.add(badge);
        return new GameReward(gameId, userId, xp, victoryBonus, rating, eloDelta, rated, topicXp, peakRating,
                ratedGames, all, version);
    }

    /** La même récompense, à la version donnée. */
    public GameReward at(long version) {
        return new GameReward(gameId, userId, xp, victoryBonus, rating, eloDelta, rated, topicXp, peakRating,
                ratedGames, badges, version);
    }
}
