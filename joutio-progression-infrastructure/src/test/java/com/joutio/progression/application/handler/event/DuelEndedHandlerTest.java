package com.joutio.progression.application.handler.event;

import com.joutio.game.domain.event.GameEvent.GameEndedEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.command.BadgeProgressCommand.RecordDuelForBadgesCommand;
import com.joutio.progression.domain.command.DuelProgressCommand.RecordDuelCommand;
import com.joutio.progression.domain.command.TopicProgressCommand.AwardTopicXpCommand;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.infrastructure.properties.AppProperties;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DuelEndedHandlerTest {

    private static final Instant ENDED = Instant.parse("2026-12-01T22:30:00Z");

    private final CommandGateway commandGateway = mock(CommandGateway.class);
    private final DuelProgressRepositoryPort duels = mock(DuelProgressRepositoryPort.class);
    private final DuelEndedHandler handler = new DuelEndedHandler(commandGateway, duels,
            new AppProperties(new AppProperties.Activity("Europe/Paris")));

    @Test
    void humanDuel_awardsXp_countsTheDuelWithTheOpponentRating_andTheBadges() {
        when(duels.findAll(List.of("u1", "u2"))).thenReturn(Map.of("u2",
                new DuelProgress("u2", 240, 240, 3, 3, 0, 0, 3, 3, 120, 2)));

        handler.on(ended("u1", "u2", "u1"));

        LocalDate parisDay = LocalDate.of(2026, 12, 1);
        verify(commandGateway).send(AwardTopicXpCommand.of("u1", "t1", "g1", 100, true, false));
        verify(commandGateway).send(RecordDuelCommand.of("u1", "g1", "u2", 240, DuelOutcome.WIN, 100, parisDay));
        verify(commandGateway).send(RecordDuelCommand.of("u2", "g1", "u1", 200, DuelOutcome.LOSS, 60, parisDay));
        verify(commandGateway).send(RecordDuelForBadgesCommand.of("u1", "g1", "t1", 150, 100, true, 3, 1, parisDay));
    }

    @Test
    void trainingAgainstTheBot_onlyRecordsTheTopicGame() {
        handler.on(ended("u1", JoutioConstants.SYSTEM_USER_ID, null));

        verify(commandGateway).send(AwardTopicXpCommand.of("u1", "t1", "g1", 100, false, true));
        verify(commandGateway, times(1)).send(any());
        verifyNoInteractions(duels);
    }

    private static GameEndedEvent ended(String player1, String player2, String winner) {
        return new GameEndedEvent("g1", winner, player1, "A", player2, "B", "t1", 100, 60, 5, 3, 3, 1, 1, 0, ENDED);
    }
}
