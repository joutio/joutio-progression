package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.TopicProgressCommand.AwardTopicXpCommand;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.MasteryTierReachedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.TopicProgress;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.joutio.progression.domain.aggregate.AggregateMatchers.has;
import static com.joutio.progression.domain.aggregate.AggregateMatchers.only;

class TopicProgressAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final AggregateTestFixture<TopicProgressAggregate> fixture =
            new AggregateTestFixture<>(TopicProgressAggregate.class);

    @Test
    void humanWin_addsScoreAndVictoryBonus_andCountsTheGame() {
        fixture.givenNoPriorActivity()
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", 100, true, false))
                .expectEventsMatching(only(TopicProgressChangedEvent.class, event -> event.gameXp() == 150
                        && event.progress().equals(new TopicProgress("u1", "t1", 150, 1, 0))));
    }

    @Test
    void botGame_isRecordedWithoutXpNorHumanGame() {
        fixture.given(changed("g0", progress(150, 1)))
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", 160, true, true))
                .expectEventsMatching(only(TopicProgressChangedEvent.class, event -> event.gameXp() == 0
                        && event.botGame() && event.progress().equals(new TopicProgress("u1", "t1", 150, 1, 1))));
    }

    @Test
    void sameGame_isCountedOnce() {
        fixture.given(changed("g1", progress(150, 1)))
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", 100, true, false))
                .expectNoEvents();
    }

    @Test
    void crossingSeveralTiers_announcesEachOneInOrder() {
        int justBelowBronze = MasteryTier.BRONZE.xpThreshold() - 1;
        int gain = MasteryTier.ARGENT.xpThreshold() - justBelowBronze;
        fixture.given(changed("g0", progress(justBelowBronze, 3)))
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", gain, false, false))
                .expectEventsMatching(Matchers.<List<EventMessage<?>>>matches(events -> events.stream()
                        .map(EventMessage::getPayload)
                        .filter(MasteryTierReachedEvent.class::isInstance)
                        .map(payload -> ((MasteryTierReachedEvent) payload).tier())
                        .toList().equals(List.of(MasteryTier.BRONZE, MasteryTier.ARGENT))));
    }

    @Test
    void firstHumanGame_neverAnnouncesIron() {
        fixture.givenNoPriorActivity()
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", 10, false, false))
                .expectEventsMatching(has(TopicProgressChangedEvent.class, event -> true));
        fixture.givenNoPriorActivity()
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", 10, false, false))
                .expectEventsMatching(Matchers.<List<EventMessage<?>>>matches(events -> events.stream()
                        .noneMatch(event -> event.getPayload() instanceof MasteryTierReachedEvent)));
    }

    @Test
    void eachEvent_carriesTheWholeProgress_atItsOwnVersion() {
        int justBelowBronze = MasteryTier.BRONZE.xpThreshold() - 1;
        int gain = MasteryTier.ARGENT.xpThreshold() - justBelowBronze;
        fixture.given(changed("g0", progress(justBelowBronze, 3)))
                .when(AwardTopicXpCommand.of("u1", "t1", "g1", gain, false, false))
                .expectEventsMatching(Matchers.<List<EventMessage<?>>>matches(events -> events.stream()
                        .map(event -> ((TopicProgressEvent) event.getPayload()).progress())
                        .map(progress -> progress.version() + ":" + progress.xp() + ":" + progress.userId())
                        .toList().equals(List.of("1:" + (justBelowBronze + gain) + ":u1",
                                "2:" + (justBelowBronze + gain) + ":u1", "3:" + (justBelowBronze + gain) + ":u1"))));
    }

    private static TopicProgress progress(int xp, int games) {
        return new TopicProgress("u1", "t1", xp, games, 0);
    }

    private static TopicProgressChangedEvent changed(String gameId, TopicProgress progress) {
        return new TopicProgressChangedEvent("u1", "t1", gameId, 0, 0, false, false, progress, AT);
    }
}
