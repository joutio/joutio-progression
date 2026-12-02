package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GameRewardRepositoryAdapter implements GameRewardRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public GameRewardRepositoryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void saveXp(String gameId, String userId, String topicId, int xp, int gameScore, boolean botGame,
                       int topicXp) {
        jdbc.getJdbcTemplate().update("""
                INSERT INTO game_reward (game_id, user_id, topic_id, xp, game_score, bot_game, topic_xp)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (game_id, user_id) DO UPDATE SET topic_id = EXCLUDED.topic_id, xp = EXCLUDED.xp,
                    game_score = EXCLUDED.game_score, bot_game = EXCLUDED.bot_game, topic_xp = EXCLUDED.topic_xp""",
                gameId, userId, topicId, xp, gameScore, botGame, topicXp);
    }

    @Override
    public void saveRating(String gameId, String userId, int rating, int ratingDelta, boolean rated) {
        jdbc.getJdbcTemplate().update("""
                INSERT INTO game_reward (game_id, user_id, rating, rating_delta, rated) VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (game_id, user_id) DO UPDATE SET rating = EXCLUDED.rating,
                    rating_delta = EXCLUDED.rating_delta, rated = EXCLUDED.rated""",
                gameId, userId, rating, ratingDelta, rated);
    }

    @Override
    public List<GameReward> findByGame(String gameId) {
        return jdbc.getJdbcTemplate().query("SELECT * FROM game_reward WHERE game_id = ?",
                (row, _) -> new GameReward(row.getString("game_id"), row.getString("user_id"),
                        row.getString("topic_id"), row.getInt("xp"), row.getInt("game_score"),
                        row.getBoolean("bot_game"), row.getInt("topic_xp"), row.getObject("rating", Integer.class),
                        row.getInt("rating_delta"), row.getBoolean("rated")), gameId);
    }

    @Override
    public List<GameXp> findGameXp(String userId, List<String> gameIds) {
        if (gameIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("""
                        SELECT game_id, xp, rating_delta, rated FROM game_reward
                        WHERE user_id = :userId AND game_id IN (:gameIds)""",
                Map.of("userId", userId, "gameIds", gameIds),
                (row, _) -> new GameXp(row.getString("game_id"), row.getInt("xp"), row.getInt("rating_delta"),
                        row.getBoolean("rated")));
    }
}
