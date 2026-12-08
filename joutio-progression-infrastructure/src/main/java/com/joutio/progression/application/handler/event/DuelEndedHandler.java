package com.joutio.progression.application.handler.event;

import com.joutio.game.domain.event.GameEvent.GameEndedEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.command.BadgeProgressCommand.RecordDuelForBadgesCommand;
import com.joutio.progression.domain.command.DuelProgressCommand.RecordDuelCommand;
import com.joutio.progression.domain.command.TopicProgressCommand.AwardTopicXpCommand;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.EloRules;
import com.joutio.progression.domain.model.ProgressionRules;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.infrastructure.properties.AppProperties;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * Fin d'une partie (game) : pour chaque joueur humain, l'XP du sujet ; pour un duel entre humains, en plus, le duel
 * compté (Elo) et les badges. Les Elo des deux joueurs avant le duel sont lus dans le read model local et portés par
 * les commandes. Chaque agrégat compte la partie une fois ; les commandes partent sans attente.
 */
@Component
@ProcessingGroup("duel-ended")
public class DuelEndedHandler {

    private final CommandGateway commandGateway;
    private final DuelProgressRepositoryPort duels;
    private final ZoneId zone;

    public DuelEndedHandler(CommandGateway commandGateway, DuelProgressRepositoryPort duels, AppProperties properties) {
        this.commandGateway = commandGateway;
        this.duels = duels;
        this.zone = ZoneId.of(properties.activity().zone());
    }

    @EventHandler
    public void on(GameEndedEvent event) {
        boolean botGame = isBot(event.player1Id()) || isBot(event.player2Id());
        LocalDate day = event.endedAt().atZone(zone).toLocalDate();
        Map<String, DuelProgress> ratings = botGame ? Map.of()
                : duels.findAll(List.of(event.player1Id(), event.player2Id()));
        award(event, event.player1Id(), event.player2Id(), event.player1FinalScore(), event.player1FastAnswers(),
                event.player1ImageCorrectAnswers(), botGame, day, ratings);
        award(event, event.player2Id(), event.player1Id(), event.player2FinalScore(), event.player2FastAnswers(),
                event.player2ImageCorrectAnswers(), botGame, day, ratings);
    }

    private void award(GameEndedEvent event, String playerId, String opponentId, int score, int fastAnswers,
                       int imageCorrectAnswers, boolean botGame, LocalDate day, Map<String, DuelProgress> ratings) {
        if (isBot(playerId)) {
            return;
        }
        boolean won = playerId.equals(event.winnerId());
        commandGateway.send(AwardTopicXpCommand.of(playerId, event.topicId(), event.gameId(), score, won, botGame));
        if (botGame) {
            return;
        }
        DuelProgress opponent = ratings.get(opponentId);
        int opponentRating = opponent == null ? EloRules.INITIAL_RATING : opponent.rating();
        commandGateway.send(RecordDuelCommand.of(playerId, event.gameId(), opponentId, opponentRating,
                DuelOutcome.of(won, event.winnerId() == null), score, day));
        commandGateway.send(RecordDuelForBadgesCommand.of(playerId, event.gameId(), event.topicId(),
                ProgressionRules.xpFor(score, won, false), score, won, fastAnswers, imageCorrectAnswers, day));
    }

    private static boolean isBot(String userId) {
        return userId == null || JoutioConstants.SYSTEM_USER_ID.equals(userId);
    }
}
