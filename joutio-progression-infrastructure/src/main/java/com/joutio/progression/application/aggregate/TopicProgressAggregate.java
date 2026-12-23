package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.TopicProgressCommand;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.TopicProgressIdentifier;
import com.joutio.progression.domain.model.CountedOnce;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.Xp;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

import java.util.List;

/**
 * La progression d'un joueur dans un sujet : chaque duel entre humains y compte une fois, et chaque palier de maîtrise
 * atteint est annoncé, dans l'ordre : le Fer au premier duel du sujet, puis chaque palier franchi.
 */
@Aggregate
public class TopicProgressAggregate implements AggregateRoot<TopicProgressAggregate, TopicProgressIdentifier> {

    @AggregateIdentifier
    private TopicProgressIdentifier topicProgressId;
    private Xp xp = Xp.none();
    private CountedOnce<GameIdentifier> awardedGames = CountedOnce.none();

    protected TopicProgressAggregate() {
    }

    @Override
    public TopicProgressIdentifier getId() {
        return topicProgressId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(TopicProgressCommand.AwardTopicXpCommand command) {
        if (awardedGames.contains(command.gameId())) {
            return;
        }
        DuelPerformance performance = command.performance();
        Xp gameXp = performance.xp();
        List<MasteryTier> reached = MasteryTier.reachedBy(xp, xp.plus(gameXp), awardedGames.empty());
        AggregateLifecycle.apply(new TopicProgressEvent.TopicXpAwardedEvent(
                command.playerId(),
                command.topicId(),
                command.gameId(),
                gameXp,
                performance.victoryBonus(),
                command.endedAt()));
        for (MasteryTier tier : reached) {
            AggregateLifecycle.apply(new TopicProgressEvent.MasteryTierReachedEvent(
                    command.playerId(),
                    command.topicId(),
                    command.gameId(),
                    tier,
                    command.endedAt()));
        }
    }

    @EventSourcingHandler
    void on(TopicProgressEvent.TopicXpAwardedEvent event) {
        this.topicProgressId = TopicProgressIdentifier.of(event.playerId(), event.topicId());
        this.xp = xp.plus(event.xp());
        this.awardedGames = awardedGames.with(event.gameId());
    }
}
