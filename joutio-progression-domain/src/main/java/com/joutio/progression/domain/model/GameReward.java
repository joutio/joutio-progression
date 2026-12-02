package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

/**
 * Ligne du read model des récompenses de duel : ce qu'une partie a rapporté à un joueur, écrit par la progression du
 * sujet (XP) puis, pour un duel humain, par la progression en duel (Elo).
 *
 * @param topicXp     XP du joueur dans le sujet après la partie
 * @param rating      Elo après la partie, {@code null} tant que le duel n'est pas compté (ou pour un entraînement)
 * @param ratingDelta variation d'Elo (0 si non classé)
 * @param rated       le duel a fait évoluer l'Elo
 */
public record GameReward(String gameId, String userId, String topicId, int xp, int gameScore, boolean botGame,
                         int topicXp, @Nullable Integer rating, int ratingDelta, boolean rated) {
}
