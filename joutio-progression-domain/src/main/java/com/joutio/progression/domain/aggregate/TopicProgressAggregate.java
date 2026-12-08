package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.TopicProgressCommand;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.ProgressionRules;
import com.joutio.progression.domain.model.TopicProgress;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * La progression d'un joueur dans un sujet ({@code topic-progress:<userId>:<topicId>}) : XP, parties humaines et
 * paliers de maîtrise. Chaque partie est comptée une fois ; un entraînement contre le bot est enregistré à 0 XP, sans
 * compter comme partie humaine. Chaque événement porte la progression entière, à la version de sa séquence.
 */
@Aggregate
public class TopicProgressAggregate {

    @AggregateIdentifier
    private String topicProgressId;
    private TopicProgress progress;
    private final Set<String> awardedGameIds = new HashSet<>();

    protected TopicProgressAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(TopicProgressCommand.AwardTopicXpCommand command) {
        if (awardedGameIds.contains(command.gameId())) {
            return;
        }
        TopicProgress before = progress == null ? TopicProgress.initial(command.userId(), command.topicId()) : progress;
        int xp = ProgressionRules.xpFor(command.gameScore(), command.won(), command.botGame());
        long version = AggregateVersion.next();
        TopicProgress after = before.after(xp, !command.botGame()).at(command.userId(), command.topicId(), version);
        Instant now = Instant.now();
        AggregateLifecycle.apply(new TopicProgressEvent.TopicProgressChangedEvent(command.userId(), command.topicId(),
                command.gameId(), xp, command.gameScore(), command.won(), command.botGame(), after, now));
        // Le Fer s'obtient à la première partie humaine (read model des déblocages), jamais ici.
        MasteryTier[] tiers = MasteryTier.values();
        for (int ordinal = before.tier().ordinal() + 1; ordinal <= after.tier().ordinal(); ordinal++) {
            AggregateLifecycle.apply(new TopicProgressEvent.MasteryTierReachedEvent(command.userId(),
                    command.topicId(), tiers[ordinal], now, after.at(command.userId(), command.topicId(), ++version)));
        }
    }

    @EventSourcingHandler
    void on(TopicProgressEvent.TopicProgressChangedEvent event) {
        this.topicProgressId = TopicProgressCommand.topicProgressId(event.userId(), event.topicId());
        this.progress = event.progress();
        this.awardedGameIds.add(event.gameId());
    }
}
