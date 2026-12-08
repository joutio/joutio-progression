package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardGrant;
import com.joutio.progression.domain.model.RewardSource;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Une ligne par récompense, à la séquence de son événement : la version des récompenses est la plus haute. */
@Component
public class PlayerRewardRepositoryAdapter implements PlayerRewardRepositoryPort {

    private final JdbcTemplate jdbc;

    public PlayerRewardRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void grant(String userId, RewardCode code, RewardSource source, Instant unlockedAt, long version) {
        jdbc.update("""
                INSERT INTO player_reward (user_id, reward_code, source, unlocked_at, version) VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (user_id, reward_code) DO NOTHING""",
                userId, code.name(), source.name(), Timestamp.from(unlockedAt), version);
    }

    @Override
    public Optional<PlayerRewards> find(String userId) {
        List<RewardGrant> grants = new ArrayList<>();
        long[] version = {-1};
        jdbc.query("SELECT reward_code, source, unlocked_at, version FROM player_reward WHERE user_id = ?", row -> {
            grants.add(new RewardGrant(RewardCode.valueOf(row.getString("reward_code")),
                    RewardSource.valueOf(row.getString("source")), row.getTimestamp("unlocked_at").toInstant()));
            version[0] = Math.max(version[0], row.getLong("version"));
        }, userId);
        return grants.isEmpty() ? Optional.empty() : Optional.of(new PlayerRewards(userId, grants, version[0]));
    }
}
