package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.TopicProgressCommand;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.Xp;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

class TopicProgressAggregateTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate DAY = LocalDate.parse("2026-12-01");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");

    private final AggregateTestFixture<TopicProgressAggregate> fixture =
            new AggregateTestFixture<>(TopicProgressAggregate.class);

    @Test
    void theFirstDuel_awardsItsXp_andReachesIron() {
        fixture.givenNoPriorActivity()
                .when(award("g1", 100, DuelOutcome.WIN))
                .expectEvents(
                        awarded("g1", 150, 50),
                        reached("g1", MasteryTier.FER));
    }

    @Test
    void aFirstDuel_withoutPoints_stillReachesIron() {
        fixture.givenNoPriorActivity()
                .when(award("g1", 0, DuelOutcome.LOSS))
                .expectEvents(
                        awarded("g1", 0, 0),
                        reached("g1", MasteryTier.FER));
    }

    @Test
    void aLaterDuel_withinItsTier_reachesNothing() {
        fixture.given(awarded("g0", 100, 0))
                .when(award("g1", 100, DuelOutcome.WIN))
                .expectEvents(awarded("g1", 150, 50));
    }

    @Test
    void aFirstDuel_crossingBronze_reachesIronThenBronze() {
        int gain = MasteryTier.BRONZE.xpThreshold();
        fixture.givenNoPriorActivity()
                .when(award("g1", gain, DuelOutcome.LOSS))
                .expectEvents(
                        awarded("g1", gain, 0),
                        reached("g1", MasteryTier.FER),
                        reached("g1", MasteryTier.BRONZE));
    }

    @Test
    void sameGame_isAwardedOnce() {
        fixture.given(awarded("g1", 150, 50))
                .when(award("g1", 100, DuelOutcome.WIN))
                .expectNoEvents();
    }

    @Test
    void crossingSeveralTiers_announcesEachOneInOrder() {
        int justBelowBronze = MasteryTier.BRONZE.xpThreshold() - 1;
        int gain = MasteryTier.ARGENT.xpThreshold() - justBelowBronze;
        fixture.given(awarded("g0", justBelowBronze, 0))
                .when(award("g1", gain, DuelOutcome.LOSS))
                .expectEvents(
                        awarded("g1", gain, 0),
                        reached("g1", MasteryTier.BRONZE),
                        reached("g1", MasteryTier.ARGENT));
    }

    private static TopicProgressEvent.MasteryTierReachedEvent reached(String gameId, MasteryTier tier) {
        return new TopicProgressEvent.MasteryTierReachedEvent(PLAYER, TOPIC, new GameIdentifier(gameId), tier, AT);
    }

    private static TopicProgressCommand.AwardTopicXpCommand award(String gameId, int score, DuelOutcome outcome) {
        return TopicProgressCommand.AwardTopicXpCommand.of(
                PLAYER,
                TOPIC,
                new GameIdentifier(gameId),
                performance(score, outcome),
                AT);
    }

    private static TopicProgressEvent.TopicXpAwardedEvent awarded(String gameId, int xp, int bonus) {
        return new TopicProgressEvent.TopicXpAwardedEvent(
                PLAYER,
                TOPIC,
                new GameIdentifier(gameId),
                new Xp(xp),
                new Xp(bonus),
                AT);
    }

    private static DuelPerformance performance(int score, DuelOutcome outcome) {
        return new DuelPerformance(new GameScore(score), outcome, AnswerCount.none(), AnswerCount.none());
    }
}
