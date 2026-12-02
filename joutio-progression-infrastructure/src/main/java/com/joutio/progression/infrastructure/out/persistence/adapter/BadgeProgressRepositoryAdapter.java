package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** L'état entier de {@code BadgeProgressAggregate}, en JSON. */
@Component
public class BadgeProgressRepositoryAdapter implements BadgeProgressRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper json;

    public BadgeProgressRepositoryAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void save(String userId, BadgeProgress progress) {
        jdbc.getJdbcTemplate().update("""
                INSERT INTO badge_progress (user_id, progress) VALUES (?, CAST(? AS jsonb))
                ON CONFLICT (user_id) DO UPDATE SET progress = EXCLUDED.progress""", userId, write(progress));
    }

    @Override
    public Map<String, BadgeProgress> findAll(List<String> userIds) {
        Map<String, BadgeProgress> byUser = new HashMap<>();
        if (userIds.isEmpty()) {
            return byUser;
        }
        jdbc.query("SELECT user_id, progress FROM badge_progress WHERE user_id IN (:ids)", Map.of("ids", userIds),
                row -> {
                    byUser.put(row.getString("user_id"), read(row.getString("progress")));
                });
        return byUser;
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
