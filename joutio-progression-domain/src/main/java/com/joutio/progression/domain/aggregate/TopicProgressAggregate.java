package com.joutio.progression.domain.aggregate;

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

/**
 * La progression d'un joueur dans un sujet : chaque duel entre humains y compte une fois, et chaque palier de maîtrise
 * franchi au-delà du Fer est annoncé. Le Fer s'obtient au premier duel (projection des déblocages), jamais ici.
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
        MasteryTier tierBefore = MasteryTier.tierFor(xp);
        MasteryTier tierAfter = MasteryTier.tierFor(xp.plus(gameXp));
        AggregateLifecycle.apply(new TopicProgressEvent.TopicXpAwardedEvent(
                command.playerId(),
                command.topicId(),
                command.gameId(),
                gameXp,
                performance.victoryBonus(),
                command.endedAt()));
        MasteryTier[] tiers = MasteryTier.values();
        for (int ordinal = tierBefore.ordinal() + 1; ordinal <= tierAfter.ordinal(); ordinal++) {
            AggregateLifecycle.apply(new TopicProgressEvent.MasteryTierReachedEvent(
                    command.playerId(),
                    command.topicId(),
                    tiers[ordinal],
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
