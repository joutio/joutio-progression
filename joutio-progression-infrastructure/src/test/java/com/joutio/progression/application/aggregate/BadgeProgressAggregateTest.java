package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeFamily;
import com.joutio.progression.domain.model.BadgeMetric;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.GameScore;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

class BadgeProgressAggregateTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.parse("2026-12-01");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final GameIdentifier GAME = new GameIdentifier("g1");

    private final AggregateTestFixture<BadgeProgressAggregate> fixture =
            new AggregateTestFixture<>(BadgeProgressAggregate.class);

    @Test
    void aFirstDuel_isCountedThenEarnsItsBadges() {
        fixture.givenNoPriorActivity()
                .when(BadgeProgressCommand.CountDuelCommand.of(PLAYER, GAME, TOPIC, lost(), DAY, AT))
                .expectEvents(
                        new BadgeProgressEvent.DuelCountedEvent(PLAYER, GAME, TOPIC, lost(), DAY, 1, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.DUELIST_FER, GAME, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.MASTER_FER, GAME, AT));
    }

    @Test
    void sameDuel_isCountedOnce() {
        fixture.given(new BadgeProgressEvent.DuelCountedEvent(PLAYER, GAME, TOPIC, lost(), DAY, 1, AT))
                .when(BadgeProgressCommand.CountDuelCommand.of(PLAYER, GAME, TOPIC, lost(), DAY, AT))
                .expectNoEvents();
    }

    @Test
    void aBadgeAlreadyEarned_isNotEarnedAgain() {
        GameIdentifier second = new GameIdentifier("g2");
        fixture.given(
                        new BadgeProgressEvent.DuelCountedEvent(PLAYER, GAME, TOPIC, lost(), DAY, 1, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.DUELIST_FER, GAME, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.MASTER_FER, GAME, AT))
                .when(BadgeProgressCommand.CountDuelCommand.of(PLAYER, second, TOPIC, lost(), DAY, AT))
                .expectEvents(new BadgeProgressEvent.DuelCountedEvent(PLAYER, second, TOPIC, lost(), DAY, null, AT));
    }

    @Test
    void aDuelOnTheNextDay_opensTheNextDayOfTheStreak() {
        GameIdentifier second = new GameIdentifier("g2");
        fixture.given(
                        new BadgeProgressEvent.DuelCountedEvent(PLAYER, GAME, TOPIC, lost(), DAY, 1, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.DUELIST_FER, GAME, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, Badge.MASTER_FER, GAME, AT))
                .when(BadgeProgressCommand.CountDuelCommand.of(PLAYER, second, TOPIC, lost(), DAY.plusDays(1), AT))
                .expectEvents(new BadgeProgressEvent.DuelCountedEvent(PLAYER, second, TOPIC, lost(), DAY.plusDays(1), 2,
                        AT));
    }

    @Test
    void aFollower_isCountedOncePerFollower() {
        PlayerIdentifier follower = new PlayerIdentifier("u2");
        fixture.given(new BadgeProgressEvent.FollowerCountedEvent(PLAYER, follower, AT))
                .when(BadgeProgressCommand.CountFollowerCommand.of(PLAYER, follower, AT))
                .expectNoEvents();
    }

    @Test
    void aChallenge_isCountedThenReachesTheChallengesLadder() {
        Badge first = Badge.ofLadder(BadgeFamily.CHALLENGES, BadgeMetric.CHALLENGES_SENT).getFirst();
        List<Object> earlier = new ArrayList<>();
        for (int challenge = 1; challenge < first.target(); challenge++) {
            earlier.add(new BadgeProgressEvent.ChallengeCountedEvent(PLAYER, new RoomIdentifier("r" + challenge), AT));
        }
        RoomIdentifier room = new RoomIdentifier("last");
        fixture.given(earlier)
                .when(BadgeProgressCommand.CountChallengeCommand.of(PLAYER, room, AT))
                .expectEvents(
                        new BadgeProgressEvent.ChallengeCountedEvent(PLAYER, room, AT),
                        new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, first, null, AT));
    }

    @Test
    void theAssiduityBadge_unlocksTheMicahReward() {
        List<Object> earlier = new ArrayList<>();
        for (int day = 0; day < 6; day++) {
            earlier.add(new BadgeProgressEvent.DuelCountedEvent(PLAYER, new GameIdentifier("g-" + day), TOPIC, lost(),
                    DAY.plusDays(day), day + 1, AT));
        }
        fixture.given(earlier)
                .when(BadgeProgressCommand.CountDuelCommand.of(PLAYER, GAME, TOPIC, lost(), DAY.plusDays(6), AT))
                .expectEventsMatching(org.axonframework.test.matchers.Matchers.payloadsMatching(
                        org.axonframework.test.matchers.Matchers.listWithAnyOf(
                                org.axonframework.test.matchers.Matchers.equalTo(
                                        new BadgeProgressEvent.RewardUnlockedEvent(PLAYER, RewardCode.MICAH_AVATAR,
                                                AT)))));
    }

    private static DuelPerformance lost() {
        return new DuelPerformance(new GameScore(30), DuelOutcome.LOSS, AnswerCount.none(), AnswerCount.none());
    }
}
