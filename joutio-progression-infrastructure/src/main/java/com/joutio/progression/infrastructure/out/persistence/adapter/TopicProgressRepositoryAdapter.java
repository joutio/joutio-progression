package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.model.TopicProgressResponse;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TopicProgressRepositoryAdapter implements TopicProgressRepositoryPort {

    private final JdbcTemplate jdbc;

    public TopicProgressRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(TopicProgressResponse progress) {
        jdbc.update("""
                INSERT INTO topic_progress (user_id, topic_id, xp, games, version) VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (user_id, topic_id) DO UPDATE
                SET xp = EXCLUDED.xp, games = EXCLUDED.games, version = EXCLUDED.version""",
                progress.userId(), progress.topicId(), progress.xp(), progress.games(), progress.version());
    }

    @Override
    public Optional<TopicProgressResponse> find(String userId, String topicId) {
        return jdbc.query("SELECT xp, games, version FROM topic_progress WHERE user_id = ? AND topic_id = ?",
                (row, _) -> new TopicProgressResponse(userId, topicId, row.getInt("xp"), row.getInt("games"),
                        row.getLong("version")), userId, topicId).stream().findFirst();
    }

    @Override
    public List<TopicProgress> findAll(String userId) {
        return jdbc.query("SELECT topic_id, xp, games FROM topic_progress WHERE user_id = ?",
                (row, _) -> TopicProgress.of(row.getString("topic_id"), row.getInt("xp"), row.getInt("games")),
                userId);
    }
}
