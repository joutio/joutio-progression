package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DuelProgressRepositoryAdapter implements DuelProgressRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public DuelProgressRepositoryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(DuelProgress progress) {
        jdbc.getJdbcTemplate().update("""
                INSERT INTO duel_progress (user_id, rating, peak_rating, rated_games, wins, draws, losses,
                                           current_win_streak, best_win_streak, best_score, version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (user_id) DO UPDATE SET
                    rating = EXCLUDED.rating, peak_rating = EXCLUDED.peak_rating, rated_games = EXCLUDED.rated_games,
                    wins = EXCLUDED.wins, draws = EXCLUDED.draws, losses = EXCLUDED.losses,
                    current_win_streak = EXCLUDED.current_win_streak, best_win_streak = EXCLUDED.best_win_streak,
                    best_score = EXCLUDED.best_score, version = EXCLUDED.version""",
                progress.userId(), progress.rating(), progress.peakRating(), progress.ratedGames(), progress.wins(),
                progress.draws(), progress.losses(), progress.currentWinStreak(), progress.bestWinStreak(),
                progress.bestScore(), progress.version());
    }

    @Override
    public Map<String, DuelProgress> findAll(List<String> userIds) {
        Map<String, DuelProgress> byUser = new HashMap<>();
        if (userIds.isEmpty()) {
            return byUser;
        }
        jdbc.query("SELECT * FROM duel_progress WHERE user_id IN (:ids)", Map.of("ids", userIds),
                row -> {
                    byUser.put(row.getString("user_id"), new DuelProgress(row.getString("user_id"),
                            row.getInt("rating"), row.getInt("peak_rating"), row.getInt("rated_games"),
                            row.getInt("wins"), row.getInt("draws"), row.getInt("losses"),
                            row.getInt("current_win_streak"), row.getInt("best_win_streak"), row.getInt("best_score"),
                            row.getLong("version")));
                });
        return byUser;
    }
}
