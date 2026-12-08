package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** L'état entier de {@code BadgeProgressAggregate}, version comprise, en JSON. */
@Component
public class BadgeProgressRepositoryAdapter implements BadgeProgressRepositoryPort {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public BadgeProgressRepositoryAdapter(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void save(BadgeProgress progress) {
        jdbc.update("""
                INSERT INTO badge_progress (user_id, progress) VALUES (?, CAST(? AS jsonb))
                ON CONFLICT (user_id) DO UPDATE SET progress = EXCLUDED.progress""",
                progress.userId(), write(progress));
    }

    @Override
    public Optional<BadgeProgress> find(String userId) {
        return jdbc.query("SELECT progress FROM badge_progress WHERE user_id = ?",
                (row, _) -> read(row.getString("progress")), userId).stream().findFirst();
    }

    private String write(BadgeProgress progress) {
        try {
            return json.writeValueAsString(progress);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Badge progress not serializable", exception);
        }
    }

    private BadgeProgress read(String value) {
        try {
            return json.readValue(value, BadgeProgress.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Badge progress not readable", exception);
        }
    }
}
