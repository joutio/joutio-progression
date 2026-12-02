package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;

import java.util.List;

/** Port sortant - read model des récompenses de duel ({@code game_reward}). */
public interface GameRewardRepositoryPort {

    /** L'XP d'une partie pour un joueur (progression du sujet) : crée la ligne ou complète celle du duel. */
    void saveXp(String gameId, String userId, String topicId, int xp, int gameScore, boolean botGame, int topicXp);

    /** L'Elo d'un duel humain pour un joueur : crée la ligne ou complète celle de l'XP. */
    void saveRating(String gameId, String userId, int rating, int ratingDelta, boolean rated);

    List<GameReward> findByGame(String gameId);

    List<GameXp> findGameXp(String userId, List<String> gameIds);
}
