package com.joutio.progression.infrastructure.out.persistence;

import com.joutio.microservice.core.domain.model.search.FilterOperator;
import com.joutio.microservice.core.infrastructure.in.api.request.FilterRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.PageRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeCounters;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EarnedBadges;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.WinStreak;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.query.BadgeProgress;
import com.joutio.progression.domain.query.BadgeUnlock;
import com.joutio.progression.domain.query.DuelProgress;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.RewardGrant;
import com.joutio.progression.domain.query.TitleUnlock;
import com.joutio.progression.domain.query.TopicProgress;
import com.joutio.progression.infrastructure.out.persistence.adapter.ActivityRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.BadgeProgressRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.DuelProgressRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.GameRewardRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.PlayerRewardRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.TopicProgressRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.adapter.UnlockRepositoryAdapter;
import com.joutio.progression.infrastructure.out.persistence.entity.TopicProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.repository.TopicProgressJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Les adaptateurs sur le vrai schéma : mapping validé par Hibernate et aller-retour de chaque record. */
@Testcontainers
@DataJpaTest(properties = {
        "spring.flyway.locations=classpath:db/migration/progression,classpath:db/migration/axon",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = ProgressionPersistenceTest.Persistence.class)
class ProgressionPersistenceTest {

    @Configuration
    @EntityScan(basePackageClasses = TopicProgressJpaEntity.class)
    @EnableJpaRepositories(basePackageClasses = TopicProgressJpaRepository.class)
    @Import({TopicProgressRepositoryAdapter.class, DuelProgressRepositoryAdapter.class,
            BadgeProgressRepositoryAdapter.class, GameRewardRepositoryAdapter.class,
            PlayerRewardRepositoryAdapter.class, UnlockRepositoryAdapter.class, ActivityRepositoryAdapter.class})
    static class Persistence {
    }

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final GameIdentifier GAME = new GameIdentifier("g1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Autowired
    private TopicProgressRepositoryAdapter topics;
    @Autowired
    private DuelProgressRepositoryAdapter duels;
    @Autowired
    private BadgeProgressRepositoryAdapter badges;
    @Autowired
    private GameRewardRepositoryAdapter gameRewards;
    @Autowired
    private PlayerRewardRepositoryAdapter rewards;
    @Autowired
    private UnlockRepositoryAdapter unlocks;
    @Autowired
    private ActivityRepositoryAdapter activities;

    @Test
    void progressions_roundTrip() {
        TopicProgress topic = new TopicProgress(PLAYER, TOPIC, new Xp(150), 1, 0);
        topics.save(topic);
        assertThat(topics.findAll(PLAYER)).containsExactly(topic);

        DuelProgress duel = new DuelProgress(PLAYER, new EloRating(210), new EloRating(210), 1, 1, 0, 0, new WinStreak(1, 1),
                new GameScore(120), 0);
        duels.save(duel);
        assertThat(duels.findAll(List.of(PLAYER))).containsEntry(PLAYER, duel);

        BadgeCounters counters = BadgeCounters.none().afterDuel(TOPIC, new DuelPerformance(new GameScore(100), DuelOutcome.WIN, new AnswerCount(3), new AnswerCount(1)), DAY);
        BadgeProgress badge = new BadgeProgress(PLAYER, counters, EarnedBadges.none().with(Badge.FIRST_WIN), 1);
        badges.save(badge);
        assertThat(badges.find(PLAYER)).contains(badge);

        GameReward reward = new GameReward(GAME, PLAYER, new Xp(150), new Xp(50), new EloRating(210), new EloChange(10),
                true, List.of(Badge.FIRST_WIN), List.of(MasteryTier.FER, MasteryTier.BRONZE), 3, 0);
        gameRewards.save(reward);
        assertThat(gameRewards.find(PLAYER, GAME)).contains(reward);
        assertThat(gameRewards.findGameXp(PLAYER, List.of(GAME))).hasSize(1);

        PlayerRewards granted = new PlayerRewards(PLAYER,
                List.of(new RewardGrant(RewardCode.MICAH_AVATAR, Badge.ASSIDUITY_BRONZE, AT)), 2);
        rewards.save(granted);
        assertThat(rewards.find(PLAYER)).contains(granted);
    }

    @Test
    void unlocks_keepTheEarliestDate() {
        unlocks.saveTitle(new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT));
        unlocks.saveTitle(new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT.plusSeconds(60)));
        unlocks.saveBadge(new BadgeUnlock(PLAYER, Badge.FIRST_WIN, AT.plusSeconds(60), null));
        unlocks.saveBadge(new BadgeUnlock(PLAYER, Badge.FIRST_WIN, AT, GAME));

        assertThat(unlocks.findByPlayerId(PLAYER).titles())
                .containsExactly(new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT));
        assertThat(unlocks.findByPlayerId(PLAYER).badges())
                .containsExactly(new BadgeUnlock(PLAYER, Badge.FIRST_WIN, AT, GAME));
    }

    @Test
    void titles_areSearchedForThePlayer_mostRecentFirst_byTier() {
        TopicIdentifier other = new TopicIdentifier("t2");
        unlocks.saveTitle(new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT));
        unlocks.saveTitle(new TitleUnlock(PLAYER, TOPIC, MasteryTier.BRONZE, AT.plusSeconds(60)));
        unlocks.saveTitle(new TitleUnlock(PLAYER, other, MasteryTier.FER, AT.plusSeconds(120)));
        unlocks.saveTitle(new TitleUnlock(new PlayerIdentifier("u2"), TOPIC, MasteryTier.FER, AT));

        SearchResponse<TitleUnlock> all = unlocks.searchTitles(PLAYER, page(List.of()));
        SearchResponse<TitleUnlock> iron = unlocks.searchTitles(PLAYER, page(List.of(
                new FilterRequest("tier", FilterOperator.EQUALS, MasteryTier.FER.name(), null, null))));

        assertThat(all.content()).extracting(TitleUnlock::unlockedAt)
                .containsExactly(AT.plusSeconds(120), AT.plusSeconds(60), AT);
        assertThat(iron.totalElements()).isEqualTo(2);
    }

    @Test
    void playedTopics_areSearchedForThePlayer_mostPlayedFirst() {
        TopicProgress few = new TopicProgress(PLAYER, new TopicIdentifier("t2"), new Xp(900), 2, 1);
        TopicProgress many = new TopicProgress(PLAYER, TOPIC, new Xp(300), 5, 4);
        topics.save(few);
        topics.save(many);
        topics.save(new TopicProgress(new PlayerIdentifier("u2"), TOPIC, new Xp(10), 9, 8));

        assertThat(topics.search(PLAYER, page(List.of())).content()).containsExactly(many, few);
    }

    private static SearchRequest page(List<FilterRequest> filters) {
        return SearchRequest.of(filters, List.of(), new PageRequest(0, 20));
    }

    @Test
    void activity_countsEachGameOnce_andIsErasedWithThePlayer() {
        assertThat(activities.countGame(PLAYER, DAY, GAME)).isTrue();
        assertThat(activities.countGame(PLAYER, DAY, GAME)).isFalse();
        activities.saveStreak(PLAYER, DayStreak.none().after(DAY));
        assertThat(activities.findDays(PLAYER, DAY, DAY)).hasSize(1);

        activities.delete(PLAYER);

        assertThat(activities.findStreak(PLAYER)).isEmpty();
        assertThat(activities.findDays(PLAYER, DAY, DAY)).isEmpty();
    }
}
