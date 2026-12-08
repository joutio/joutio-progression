package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.BadgeRules;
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
 * Les badges d'un joueur ({@code badge-progress:<userId>}) : compteurs des duels humains et des faits hors duel, badges
 * acquis. Chaque fait est compté une fois ; les badges sont évalués sur les compteurs à jour ({@link BadgeRules}), dans
 * l'ordre du catalogue. Un entraînement contre le bot n'arrive jamais ici. Chaque événement, badge acquis compris,
 * porte l'état entier, à la version de sa séquence.
 */
@Aggregate
public class BadgeProgressAggregate {

    @AggregateIdentifier
    private String badgeProgressId;
    private BadgeProgress progress;
    private final Set<String> countedSources = new HashSet<>();

    protected BadgeProgressAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(BadgeProgressCommand.RecordDuelForBadgesCommand command) {
        String sourceKey = "game:" + command.gameId();
        if (countedSources.contains(sourceKey)) {
            return;
        }
        BadgeProgress counted = current(command.userId()).afterDuel(command.topicId(), command.xp(),
                command.gameScore(), command.won(), command.fastAnswers(), command.imageCorrectAnswers(), command.day());
        Set<Badge> earned = BadgeRules.evaluate(
                counted.duelFacts(command.topicId(), command.gameScore(), command.won(), command.fastAnswers()),
                counted.badges());
        change(command.userId(), sourceKey, counted, earned, command.gameId());
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(BadgeProgressCommand.RecordBadgeCounterCommand command) {
        String sourceKey = command.metric() + ":" + command.sourceId();
        if (countedSources.contains(sourceKey)) {
            return;
        }
        BadgeProgress counted = current(command.userId()).afterCounter(command.metric());
        change(command.userId(), sourceKey, counted, BadgeRules.evaluateCounters(counted.counterFacts(),
                counted.badges()), null);
    }

    @EventSourcingHandler
    void on(BadgeProgressEvent.BadgeProgressChangedEvent event) {
        this.badgeProgressId = BadgeProgressCommand.badgeProgressId(event.userId());
        this.progress = event.progress();
        this.countedSources.add(event.sourceKey());
    }

    private BadgeProgress current(String userId) {
        return progress == null ? BadgeProgress.initial(userId) : progress;
    }

    private void change(String userId, String sourceKey, BadgeProgress counted, Set<Badge> earned, String gameId) {
        Instant now = Instant.now();
        long version = AggregateVersion.next();
        BadgeProgress state = counted.withBadges(earned).at(userId, version);
        AggregateLifecycle.apply(new BadgeProgressEvent.BadgeProgressChangedEvent(userId, sourceKey, state, now));
        for (Badge badge : earned) {
            AggregateLifecycle.apply(new BadgeProgressEvent.BadgeEarnedEvent(userId, badge, now, gameId,
                    state.at(userId, ++version)));
        }
    }
}
