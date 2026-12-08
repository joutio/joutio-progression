package com.joutio.progression.infrastructure.out.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;
import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.infrastructure.out.persistence.adapter.BadgeProgressRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.DuelProgressRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.GameRewardRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.PlayerRewardRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.TopicProgressRepositoryAdapter;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * La V2 sur des données de la V1 (versions reprises de l'event store, récompense de partie remodelée), puis les
 * adaptateurs des records sur le vrai schéma.
 */
@Testcontainers
class ProgressionSchemaTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private static JdbcTemplate jdbc;
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeAll
    static void legacyDataThenV2() {
        DataSource dataSource = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(),
                POSTGRES.getPassword());
        jdbc = new JdbcTemplate(dataSource);
        flyway(dataSource, "1").migrate();
        jdbc.update("INSERT INTO topic_progress VALUES ('u1', 't1', 150, 1, 3)");
        jdbc.update("INSERT INTO duel_progress VALUES ('u1', 210, 210, 1, 1, 0, 0, 1, 1, 120)");
        jdbc.update("""
                INSERT INTO badge_progress VALUES ('u1', '{"humanDuels": 1, "humanWins": 1, "currentWinStreak": 1,
                    "bestWinStreak": 1, "perfectDuels": 0, "fastAnswersTotal": 0, "imageCorrectTotal": 0,
                    "xpByTopic": {"t1": 150}, "currentDayStreak": 1, "longestDayStreak": 1,
                    "lastActiveDay": "2026-12-01", "followersGained": 0, "challengesSent": 0,
                    "badges": ["FIRST_WIN"]}')""");
        jdbc.update("INSERT INTO player_reward VALUES ('u1', 'MICAH_AVATAR', 'BADGE', now())");
        jdbc.update("""
                INSERT INTO game_reward (game_id, user_id, topic_id, xp, game_score, bot_game, topic_xp, rating,
                                         rating_delta, rated)
                VALUES ('g1', 'u1', 't1', 150, 100, false, 150, 210, 10, true)""");
        jdbc.update("INSERT INTO badge_unlock VALUES ('u1', 'FIRST_WIN', now(), 'g1')");
        for (String aggregate : List.of("duel-progress:u1", "badge-progress:u1", "reward-progress:u1")) {
            for (int sequence = 0; sequence < 3; sequence++) {
                jdbc.update("""
                        INSERT INTO domain_event_entry (global_index, event_identifier, payload, payload_type,
                                                        time_stamp, aggregate_identifier, sequence_number)
                        VALUES (nextval('domain_event_entry_seq'), gen_random_uuid()::text, '\\x00', 'x', 'now', ?, ?)""",
                        aggregate, sequence);
            }
        }
        flyway(dataSource, "latest").migrate();
    }

    private static Flyway flyway(DataSource dataSource, String target) {
        return Flyway.configure().dataSource(dataSource)
                .locations("classpath:db/migration/progression", "classpath:db/migration/axon")
                .target(target).load();
    }

    @Test
    void v2_takesTheVersionsFromTheEventStore() {
        assertThat(new TopicProgressRepositoryAdapter(jdbc).find("u1", "t1").orElseThrow().version()).isEqualTo(2);
        assertThat(new DuelProgressRepositoryAdapter(new NamedParameterJdbcTemplate(jdbc)).findAll(List.of("u1"))
                .get("u1")).isEqualTo(new DuelProgress("u1", 210, 210, 1, 1, 0, 0, 1, 1, 120, 2));
        BadgeProgress badges = new BadgeProgressRepositoryAdapter(jdbc, JSON).find("u1").orElseThrow();
        assertThat(badges.userId()).isEqualTo("u1");
        assertThat(badges.version()).isEqualTo(2);
        assertThat(badges.badges()).containsExactly(Badge.FIRST_WIN);
        PlayerRewards rewards = new PlayerRewardRepositoryAdapter(jdbc).find("u1").orElseThrow();
        assertThat(rewards.version()).isEqualTo(2);
        assertThat(rewards.has(RewardCode.MICAH_AVATAR)).isTrue();
    }

    @Test
    void v2_reshapesTheLegacyGameReward() {
        GameRewardRepositoryAdapter adapter = new GameRewardRepositoryAdapter(new NamedParameterJdbcTemplate(jdbc), JSON);
        assertThat(adapter.find("u1", "g1")).contains(
                new GameReward("g1", "u1", 150, 50, 210, 10, true, 150, null, 0, List.of(Badge.FIRST_WIN), 0));
        assertThat(adapter.findGameXp("u1", List.of("g1"))).containsExactly(new GameXp("g1", 150, 10, true));
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM information_schema.tables
                WHERE table_name IN ('live_version', 'game_reward_version')""", Long.class)).isZero();
    }

    @Test
    void records_roundTrip() {
        GameRewardRepositoryAdapter gameRewards =
                new GameRewardRepositoryAdapter(new NamedParameterJdbcTemplate(jdbc), JSON);
        GameReward reward = new GameReward("g2", "u2", 60, 0, null, 0, false, 60, null, 0, List.of(), 0);
        gameRewards.save(reward);
        gameRewards.save(reward.withDuel(190, -10, true, 200, 1).withBadge(Badge.MASTER_FER).at(1));
        assertThat(gameRewards.find("u2", "g2").orElseThrow().badges()).containsExactly(Badge.MASTER_FER);
        assertThat(gameRewards.find("u2", "g2").orElseThrow().version()).isEqualTo(1);

        TopicProgressRepositoryAdapter topics = new TopicProgressRepositoryAdapter(jdbc);
        topics.save(new TopicProgress("u2", "t1", 60, 1, 0));
        assertThat(topics.findAll("u2")).containsExactly(new TopicProgress("u2", "t1", 60, 1, 0));

        BadgeProgressRepositoryAdapter badges = new BadgeProgressRepositoryAdapter(jdbc, JSON);
        BadgeProgress state = new BadgeProgress("u2", 1, 0, 0, 0, 0, 0, 0, Map.of("t1", 60), 1, 1, null, 0, 0,
                Set.of(Badge.MASTER_FER), 1);
        badges.save(state);
        assertThat(badges.find("u2")).contains(state);

        PlayerRewardRepositoryAdapter rewards = new PlayerRewardRepositoryAdapter(jdbc);
        rewards.grant("u2", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT, 4);
        rewards.grant("u2", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT, 9);
        assertThat(rewards.find("u2").orElseThrow().version()).isEqualTo(4);
        assertThat(rewards.find("u3")).isEmpty();
    }
}
