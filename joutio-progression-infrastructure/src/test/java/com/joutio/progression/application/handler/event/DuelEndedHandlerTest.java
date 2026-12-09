package com.joutio.progression.application.handler.event;

import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.WinStreak;

import com.joutio.game.domain.model.PlayerName;
import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.command.TopicProgressCommand;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.query.DuelProgress;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;

class DuelEndedHandlerTest {

    private static final Instant ENDED = Instant.parse("2026-12-01T22:30:00Z");
    private static final LocalDate PARIS_DAY = LocalDate.of(2026, 12, 1);
    private static final PlayerIdentifier FIRST = new PlayerIdentifier("u1");
    private static final PlayerIdentifier SECOND = new PlayerIdentifier("u2");
    private static final GameIdentifier GAME = new GameIdentifier("g1");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");

    private final CommandGateway commandGateway = mock(CommandGateway.class);
    private final DuelProgressRepositoryPort duels = mock(DuelProgressRepositoryPort.class);
    private final DuelEndedHandler handler = new DuelEndedHandler(commandGateway, duels,
            ZoneId.of("Europe/Paris"));

    @Test
    void humanDuel_awardsXp_countsTheDuelWithTheOpponentRating_andTheBadges() {
        when(duels.findAll(List.of(FIRST, SECOND)))
                .thenReturn(Map.of(SECOND, new DuelProgress(SECOND, new EloRating(240), new EloRating(240), 3, 3, 0, 0, new WinStreak(3, 3), new GameScore(120), 2)));

        handler.on(ended("u1", "u2", "u1"));

        DuelPerformance winner = new DuelPerformance(new GameScore(100), DuelOutcome.WIN, new AnswerCount(3), new AnswerCount(1));
        DuelPerformance loser = new DuelPerformance(new GameScore(60), DuelOutcome.LOSS, new AnswerCount(1), new AnswerCount(0));
        verify(commandGateway).send(TopicProgressCommand.AwardTopicXpCommand.of(FIRST, TOPIC, GAME, winner, ENDED));
        verify(commandGateway).send(TopicProgressCommand.AwardTopicXpCommand.of(SECOND, TOPIC, GAME, loser, ENDED));
        verify(commandGateway).send(DuelProgressCommand.RecordDuelCommand.of(
                FIRST, GAME, SECOND, new EloRating(240), winner, PARIS_DAY, ENDED));
        verify(commandGateway).send(DuelProgressCommand.RecordDuelCommand.of(
                SECOND, GAME, FIRST, EloRating.initial(), loser, PARIS_DAY, ENDED));
        verify(commandGateway).send(BadgeProgressCommand.CountDuelCommand.of(
                FIRST, GAME, TOPIC, winner, PARIS_DAY, ENDED));
        verify(commandGateway).send(BadgeProgressCommand.CountDuelCommand.of(
                SECOND, GAME, TOPIC, loser, PARIS_DAY, ENDED));
    }

    @Test
    void training_doesNotReachTheDomain() {
        handler.on(ended("u1", JoutioConstants.SYSTEM_USER_ID, null));

        verifyNoInteractions(commandGateway);
        verifyNoInteractions(duels);
    }

    private static GameEvent.GameEndedEvent ended(String first, String second, String winner) {
        com.joutio.game.domain.identifier.PlayerIdentifier winnerId = null;
        if (winner != null) {
            winnerId = new com.joutio.game.domain.identifier.PlayerIdentifier(winner);
        }
        return new GameEvent.GameEndedEvent(
                new com.joutio.game.domain.identifier.GameIdentifier("g1"),
                winnerId,
                new com.joutio.game.domain.identifier.PlayerIdentifier(first),
                new PlayerName("A"),
                new com.joutio.game.domain.identifier.PlayerIdentifier(second),
                new PlayerName("B"),
                new com.joutio.game.domain.identifier.TopicIdentifier("t1"),
                100, 60, 5, 3, 3, 1, 1, 0,
                ENDED);
    }
}
