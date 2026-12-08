package com.joutio.progression.application.handler.event;

import com.joutio.progression.domain.command.GameRewardCommand.RecordGameBadgeCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameDuelCommand;
import com.joutio.progression.domain.command.GameRewardCommand.RecordGameXpCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.DuelProgressEvent.DuelProgressChangedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Compte ce qu'une partie rapporte à chaque joueur ({@code GameRewardAggregate}) : l'XP du sujet, le duel compté
 * (Elo), les badges qu'elle débloque. Sans état ; chaque commande nomme sa source, l'agrégat ne compte rien deux fois.
 */
@Component
@DisallowReplay
@ProcessingGroup("game-reward-policy")
public class GameRewardPolicy {

    private final CommandGateway commands;

    public GameRewardPolicy(CommandGateway commands) {
        this.commands = commands;
    }

    @EventHandler
    public void on(TopicProgressChangedEvent event) {
        commands.send(RecordGameXpCommand.of(event.userId(), event.gameId(), event.gameXp(), event.gameScore(),
                event.botGame(), event.progress().xp()));
    }

    @EventHandler
    public void on(DuelProgressChangedEvent event) {
        commands.send(RecordGameDuelCommand.of(event.userId(), event.gameId(), event.progress().rating(),
                event.ratingDelta(), event.rated(), event.progress().peakRating(), event.progress().ratedGames()));
    }

    @EventHandler
    public void on(BadgeEarnedEvent event) {
        if (event.gameId() != null) {
            commands.send(RecordGameBadgeCommand.of(event.userId(), event.gameId(), event.badge()));
        }
    }
}
