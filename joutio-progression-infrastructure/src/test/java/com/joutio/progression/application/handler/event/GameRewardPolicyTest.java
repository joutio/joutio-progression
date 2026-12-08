package com.joutio.progression.application.handler.event;

import com.joutio.progression.domain.command.GameRewardCommand.RecordGameBadgeCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameDuelCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameXpCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.DuelProgressEvent.DuelProgressChangedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.TopicProgress;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class GameRewardPolicyTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final CommandGateway commands = mock(CommandGateway.class);
    private final GameRewardPolicy policy = new GameRewardPolicy(commands);

    @Test
    void topicXp_isCountedInTheRewardOfTheGame() {
        policy.on(new TopicProgressChangedEvent("u1", "t1", "g1", 150, 100, true, false,
                new TopicProgress("u1", "t1", 900, 5, 4), AT));

        verify(commands).send(RecordGameXpCommand.of("u1", "g1", 150, 100, false, 900));
    }

    @Test
    void duel_isCountedWithTheRatingAfterTheGame() {
        policy.on(new DuelProgressChangedEvent("u1", "g1", "u2", LocalDate.of(2026, 12, 1),
                new DuelProgress("u1", 210, 230, 4, 3, 0, 1, 1, 2, 140, 3), 10, true, AT));

        verify(commands).send(RecordGameDuelCommand.of("u1", "g1", 210, 10, true, 230, 4));
    }

    @Test
    void onlyBadgesEarnedByAGame_areCounted() {
        policy.on(new BadgeEarnedEvent("u1", Badge.FIRST_WIN, AT, "g1", null));
        verify(commands).send(RecordGameBadgeCommand.of("u1", "g1", Badge.FIRST_WIN));
        CommandGateway none = mock(CommandGateway.class);
        new GameRewardPolicy(none).on(new BadgeEarnedEvent("u1", Badge.CHALLENGES_FER, AT, null, null));
        verifyNoInteractions(none);
    }
}
