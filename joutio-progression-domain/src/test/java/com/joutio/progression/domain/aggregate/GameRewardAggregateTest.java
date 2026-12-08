package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.GameRewardCommand.RecordGameBadgeCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameDuelCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameXpCommand;
import com.joutio.progression.domain.event.GameRewardEvent.GameRewardChangedEvent;
import com.joutio.progression.domain.event.GameRewardEvent.Source;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.GameReward;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.joutio.progression.domain.aggregate.AggregateMatchers.only;

class GameRewardAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final AggregateTestFixture<GameRewardAggregate> fixture =
            new AggregateTestFixture<>(GameRewardAggregate.class);

    @Test
    void xp_withItsVictoryBonus_andTheTopicXp() {
        fixture.givenNoPriorActivity()
                .when(RecordGameXpCommand.of("u1", "g1", 150, 100, false, 900))
                .expectEventsMatching(only(GameRewardChangedEvent.class, event -> event.source() == Source.XP
                        && event.reward().equals(new GameReward("g1", "u1", 150, 50, null, 0, false, 900, null, 0,
                        List.of(), 0))));
    }

    @Test
    void trainingAgainstTheBot_hasNoVictoryBonus() {
        fixture.givenNoPriorActivity()
                .when(RecordGameXpCommand.of("u1", "g1", 0, 160, true, 300))
                .expectEventsMatching(only(GameRewardChangedEvent.class, event -> event.reward().xp() == 0
                        && event.reward().victoryBonus() == 0 && event.reward().topicXp() == 300));
    }

    @Test
    void duelThenBadges_completeTheReward_inArrivalOrder() {
        GameReward xp = GameReward.empty("u1", "g1").withXp(150, 50, 900).at(0);
        fixture.given(changed(Source.XP, xp))
                .when(RecordGameDuelCommand.of("u1", "g1", 210, 10, true, 230, 4))
                .expectEventsMatching(only(GameRewardChangedEvent.class, event -> event.reward().equals(
                        new GameReward("g1", "u1", 150, 50, 210, 10, true, 900, 230, 4, List.of(), 1))));
        GameReward duel = xp.withDuel(210, 10, true, 230, 4).at(1);
        fixture.given(changed(Source.XP, xp), changed(Source.DUEL, duel))
                .when(RecordGameBadgeCommand.of("u1", "g1", Badge.FIRST_WIN))
                .expectEventsMatching(only(GameRewardChangedEvent.class, event ->
                        event.reward().badges().equals(List.of(Badge.FIRST_WIN)) && event.reward().version() == 2
                                && event.reward().rating() == 210));
    }

    @Test
    void eachSource_isCountedOnce() {
        GameReward xp = GameReward.empty("u1", "g1").withXp(150, 50, 900).at(0);
        fixture.given(changed(Source.XP, xp))
                .when(RecordGameXpCommand.of("u1", "g1", 150, 100, false, 900))
                .expectNoEvents();
        GameReward duel = xp.withDuel(210, 10, true, 230, 4).at(1);
        fixture.given(changed(Source.XP, xp), changed(Source.DUEL, duel))
                .when(RecordGameDuelCommand.of("u1", "g1", 210, 10, true, 230, 4))
                .expectNoEvents();
        GameReward badge = duel.withBadge(Badge.FIRST_WIN).at(2);
        fixture.given(changed(Source.XP, xp), changed(Source.BADGE, badge))
                .when(RecordGameBadgeCommand.of("u1", "g1", Badge.FIRST_WIN))
                .expectNoEvents();
    }

    @Test
    void aDuelCountedBeforeTheXp_stillTakesTheXp() {
        GameReward duel = GameReward.empty("u1", "g1").withDuel(190, -10, true, 200, 2).at(0);
        fixture.given(changed(Source.DUEL, duel))
                .when(RecordGameXpCommand.of("u1", "g1", 60, 60, false, 300))
                .expectEventsMatching(only(GameRewardChangedEvent.class, event -> event.reward().xp() == 60
                        && event.reward().rating() == 190 && event.reward().version() == 1));
    }

    private static GameRewardChangedEvent changed(Source source, GameReward reward) {
        return new GameRewardChangedEvent("u1", "g1", source, reward, AT);
    }
}
