package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.GameRewardCommand;
import com.joutio.progression.domain.event.GameRewardEvent;
import com.joutio.progression.domain.event.GameRewardEvent.Source;
import com.joutio.progression.domain.model.GameReward;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;

/**
 * Ce qu'une partie a rapporté à un joueur ({@code game-reward:<userId>:<gameId>}) : XP, Elo, cumuls du duel et badges
 * débloqués. Nourri par {@code GameRewardPolicy} sur les événements de progression de la partie ; chaque source est
 * comptée une fois (l'XP, le duel, chaque badge), dans l'ordre où elle arrive. Chaque événement porte la récompense
 * entière, à la version de sa séquence.
 */
@Aggregate
public class GameRewardAggregate {

    @AggregateIdentifier
    private String gameRewardId;
    private GameReward reward;
    private boolean xpCounted;
    private boolean duelCounted;

    protected GameRewardAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(GameRewardCommand.RecordGameXpCommand command) {
        if (xpCounted) {
            return;
        }
        int victoryBonus = command.botGame() ? 0 : Math.max(0, command.gameXp() - command.gameScore());
        change(command.userId(), command.gameId(), Source.XP,
                current(command.userId(), command.gameId()).withXp(command.gameXp(), victoryBonus, command.topicXp()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(GameRewardCommand.RecordGameDuelCommand command) {
        if (duelCounted) {
            return;
        }
        change(command.userId(), command.gameId(), Source.DUEL, current(command.userId(), command.gameId())
                .withDuel(command.rating(), command.eloDelta(), command.rated(), command.peakRating(),
                        command.ratedGames()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(GameRewardCommand.RecordGameBadgeCommand command) {
        GameReward current = current(command.userId(), command.gameId());
        if (current.badges().contains(command.badge())) {
            return;
        }
        change(command.userId(), command.gameId(), Source.BADGE, current.withBadge(command.badge()));
    }

    @EventSourcingHandler
    void on(GameRewardEvent.GameRewardChangedEvent event) {
        this.gameRewardId = GameRewardCommand.gameRewardId(event.userId(), event.gameId());
        this.reward = event.reward();
        this.xpCounted |= event.source() == Source.XP;
        this.duelCounted |= event.source() == Source.DUEL;
    }

    private GameReward current(String userId, String gameId) {
        return reward == null ? GameReward.empty(userId, gameId) : reward;
    }

    private static void change(String userId, String gameId, Source source, GameReward next) {
        AggregateLifecycle.apply(new GameRewardEvent.GameRewardChangedEvent(userId, gameId, source,
                next.at(AggregateVersion.next()), Instant.now()));
    }
}
