package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Le record {@link GameReward} tel que l'agrégat le porte, badges en JSON. */
@Component
public class GameRewardRepositoryAdapter implements GameRewardRepositoryPort {

    private static final TypeReference<List<Badge>> BADGES = new TypeReference<>() {
    };

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper json;

    public GameRewardRepositoryAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void save(GameReward reward) {
        jdbc.getJdbcTemplate().update("""
                INSERT INTO game_reward (game_id, user_id, xp, victory_bonus, rating, elo_delta, rated, topic_xp,
                                         peak_rating, rated_games, badges, version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb), ?)
                ON CONFLICT (game_id, user_id) DO UPDATE SET xp = EXCLUDED.xp,
                    victory_bonus = EXCLUDED.victory_bonus, rating = EXCLUDED.rating, elo_delta = EXCLUDED.elo_delta,
                    rated = EXCLUDED.rated, topic_xp = EXCLUDED.topic_xp, peak_rating = EXCLUDED.peak_rating,
                    rated_games = EXCLUDED.rated_games, badges = EXCLUDED.badges, version = EXCLUDED.version""",
                reward.gameId(), reward.userId(), reward.xp(), reward.victoryBonus(), reward.rating(),
                reward.eloDelta(), reward.rated(), reward.topicXp(), reward.peakRating(), reward.ratedGames(),
                write(reward.badges()), reward.version());
    }

    @Override
    public Optional<GameReward> find(String userId, String gameId) {
        return jdbc.getJdbcTemplate().query("SELECT * FROM game_reward WHERE game_id = ? AND user_id = ?",
                (row, _) -> toDomain(row), gameId, userId).stream().findFirst();
    }

    @Override
    public List<GameXp> findGameXp(String userId, List<String> gameIds) {
        if (gameIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("""
                        SELECT game_id, xp, elo_delta, rated FROM game_reward
                        WHERE user_id = :userId AND game_id IN (:gameIds)""",
                Map.of("userId", userId, "gameIds", gameIds),
                (row, _) -> new GameXp(row.getString("game_id"), row.getInt("xp"), row.getInt("elo_delta"),
                        row.getBoolean("rated")));
    }

    private GameReward toDomain(ResultSet row) throws SQLException {
        return new GameReward(row.getString("game_id"), row.getString("user_id"), row.getInt("xp"),
                row.getInt("victory_bonus"), row.getObject("rating", Integer.class), row.getInt("elo_delta"),
                row.getBoolean("rated"), row.getInt("topic_xp"), row.getObject("peak_rating", Integer.class),
                row.getInt("rated_games"), read(row.getString("badges")), row.getLong("version"));
    }

    private String write(List<Badge> badges) {
        try {
            return json.writeValueAsString(badges);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Game reward badges not serializable", exception);
        }
    }

    private List<Badge> read(String value) {
        try {
            return json.readValue(value, BADGES);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Game reward badges not readable", exception);
        }
    }
}
