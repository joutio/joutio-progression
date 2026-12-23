package com.joutio.progression.application.handler.event;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.command.TopicProgressCommand;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.query.DuelProgress;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * Fin d'un duel entre humains (game) : pour chaque joueur, l'XP du sujet, le duel compté (Elo) et les badges. Un
 * entraînement contre le bot ne fait rien progresser et n'atteint pas le domaine. L'Elo des deux joueurs avant le duel
 * est lu dans le read model local et porté par les commandes ; chaque agrégat compte la partie une fois. Les commandes
 * partent sans attente.
 */
@Component
@ProcessingGroup("duel-ended")
public class DuelEndedHandler {

    private final CommandGateway commandGateway;
    private final DuelProgressRepositoryPort duels;
    private final ZoneId zone;

    public DuelEndedHandler(CommandGateway commandGateway, DuelProgressRepositoryPort duels, ZoneId activityZone) {
        this.commandGateway = commandGateway;
        this.duels = duels;
        this.zone = activityZone;
    }

    @EventHandler
    public void on(GameEvent.GameEndedEvent event) {
        PlayerIdentifier first = new PlayerIdentifier(event.player1Id().value());
        PlayerIdentifier second = new PlayerIdentifier(event.player2Id().value());
        if (isBot(first) || isBot(second)) {
            return;
        }
        Map<PlayerIdentifier, DuelProgress> ratings = duels.findAll(List.of(first, second));
        Side firstSide = new Side(
                first,
                second,
                event.player1FinalScore(),
                event.player1FastAnswers(),
                event.player1ImageCorrectAnswers());
        Side secondSide = new Side(
                second,
                first,
                event.player2FinalScore(),
                event.player2FastAnswers(),
                event.player2ImageCorrectAnswers());
        record(event, firstSide, ratingOf(second, ratings));
        record(event, secondSide, ratingOf(first, ratings));
    }

    /** Un joueur dans le duel, tel que game le termine. */
    private record Side(PlayerIdentifier playerId,
                        PlayerIdentifier opponentId,
                        int score,
                        int fastAnswers,
                        int imageCorrectAnswers) {
    }

    private void record(GameEvent.GameEndedEvent event, Side side, EloRating opponentRating) {
        PlayerIdentifier playerId = side.playerId();
        GameIdentifier gameId = new GameIdentifier(event.gameId().value());
        TopicIdentifier topicId = new TopicIdentifier(event.topicId().value());
        LocalDate day = event.endedAt().atZone(zone).toLocalDate();
        DuelPerformance performance = new DuelPerformance(
                new GameScore(side.score()),
                outcomeOf(event, playerId),
                new AnswerCount(side.fastAnswers()),
                new AnswerCount(side.imageCorrectAnswers()));
        commandGateway.send(TopicProgressCommand.AwardTopicXpCommand.of(
                playerId,
                topicId,
                gameId,
                performance,
                event.endedAt()));
        commandGateway.send(DuelProgressCommand.RecordDuelCommand.of(
                playerId,
                gameId,
                side.opponentId(),
                opponentRating,
                performance,
                day,
                event.endedAt()));
        commandGateway.send(BadgeProgressCommand.CountDuelCommand.of(
                playerId,
                gameId,
                topicId,
                performance,
                day,
                event.endedAt()));
    }

    private static DuelOutcome outcomeOf(GameEvent.GameEndedEvent event, PlayerIdentifier playerId) {
        if (event.winnerId() == null) {
            return DuelOutcome.DRAW;
        }
        if (playerId.value().equals(event.winnerId().value())) {
            return DuelOutcome.WIN;
        }
        return DuelOutcome.LOSS;
    }

    /** L'Elo de l'adversaire avant le duel ; un joueur sans duel compté est à l'Elo de départ. */
    private static EloRating ratingOf(PlayerIdentifier playerId, Map<PlayerIdentifier, DuelProgress> ratings) {
        DuelProgress progress = ratings.get(playerId);
        if (progress == null) {
            return EloRating.initial();
        }
        return progress.rating();
    }

    private static boolean isBot(PlayerIdentifier playerId) {
        return JoutioConstants.SYSTEM_USER_ID.equals(playerId.value());
    }
}
