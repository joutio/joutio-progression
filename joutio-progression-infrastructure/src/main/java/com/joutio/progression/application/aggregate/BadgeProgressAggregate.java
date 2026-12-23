package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.identifier.BadgeProgressIdentifier;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeCounters;
import com.joutio.progression.domain.model.BadgeRules;
import com.joutio.progression.domain.model.CountedOnce;
import com.joutio.progression.domain.model.EarnedBadges;
import com.joutio.progression.domain.model.RewardRules;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * Les badges d'un joueur : chaque fait (duel, abonné, défi) compte une fois, et un badge ne s'acquiert qu'une fois,
 * évalué sur les compteurs à jour ({@link BadgeRules}).
 */
@Aggregate
public class BadgeProgressAggregate implements AggregateRoot<BadgeProgressAggregate, BadgeProgressIdentifier> {

    @AggregateIdentifier
    private BadgeProgressIdentifier badgeProgressId;
    private BadgeCounters counters = BadgeCounters.none();
    private EarnedBadges earned = EarnedBadges.none();
    private CountedOnce<GameIdentifier> countedGames = CountedOnce.none();
    private CountedOnce<PlayerIdentifier> countedFollowers = CountedOnce.none();
    private CountedOnce<RoomIdentifier> countedChallenges = CountedOnce.none();

    protected BadgeProgressAggregate() {
    }

    @Override
    public BadgeProgressIdentifier getId() {
        return badgeProgressId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(BadgeProgressCommand.CountDuelCommand command) {
        if (countedGames.contains(command.gameId())) {
            return;
        }
        BadgeCounters counted = counters.afterDuel(command.topicId(), command.performance(), command.day());
        List<Badge> newlyEarned = BadgeRules.newlyEarned(counted, command.performance(), earned);
        Integer openedStreakDay = null;
        if (counters.dayStreak().opens(command.day())) {
            openedStreakDay = counted.dayStreak().currentStreak();
        }
        AggregateLifecycle.apply(new BadgeProgressEvent.DuelCountedEvent(
                command.playerId(),
                command.gameId(),
                command.topicId(),
                command.performance(),
                command.day(),
                openedStreakDay,
                command.endedAt()));
        earn(command.playerId(), newlyEarned, command.gameId(), command.endedAt());
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(BadgeProgressCommand.CountFollowerCommand command) {
        if (countedFollowers.contains(command.followerId())) {
            return;
        }
        BadgeCounters counted = counters.afterFollower();
        List<Badge> newlyEarned = BadgeRules.newlyEarned(counted, null, earned);
        AggregateLifecycle.apply(new BadgeProgressEvent.FollowerCountedEvent(
                command.playerId(),
                command.followerId(),
                command.followedAt()));
        earn(command.playerId(), newlyEarned, null, command.followedAt());
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(BadgeProgressCommand.CountChallengeCommand command) {
        if (countedChallenges.contains(command.roomId())) {
            return;
        }
        BadgeCounters counted = counters.afterChallenge();
        List<Badge> newlyEarned = BadgeRules.newlyEarned(counted, null, earned);
        AggregateLifecycle.apply(new BadgeProgressEvent.ChallengeCountedEvent(
                command.playerId(),
                command.roomId(),
                command.completedAt()));
        earn(command.playerId(), newlyEarned, null, command.completedAt());
    }

    @EventSourcingHandler
    void on(BadgeProgressEvent.DuelCountedEvent event) {
        this.badgeProgressId = BadgeProgressIdentifier.of(event.playerId());
        this.counters = counters.afterDuel(event.topicId(), event.performance(), event.day());
        this.countedGames = countedGames.with(event.gameId());
    }

    @EventSourcingHandler
    void on(BadgeProgressEvent.FollowerCountedEvent event) {
        this.badgeProgressId = BadgeProgressIdentifier.of(event.playerId());
        this.counters = counters.afterFollower();
        this.countedFollowers = countedFollowers.with(event.followerId());
    }

    @EventSourcingHandler
    void on(BadgeProgressEvent.ChallengeCountedEvent event) {
        this.badgeProgressId = BadgeProgressIdentifier.of(event.playerId());
        this.counters = counters.afterChallenge();
        this.countedChallenges = countedChallenges.with(event.roomId());
    }

    @EventSourcingHandler
    void on(BadgeProgressEvent.BadgeEarnedEvent event) {
        this.earned = earned.with(event.badge());
    }

    private static void earn(PlayerIdentifier playerId,
                             List<Badge> newlyEarned,
                             @Nullable GameIdentifier gameId,
                             Instant earnedAt) {
        for (Badge badge : newlyEarned) {
            AggregateLifecycle.apply(new BadgeProgressEvent.BadgeEarnedEvent(
                    playerId,
                    badge,
                    gameId,
                    earnedAt));
            RewardRules.forBadge(badge).ifPresent(reward -> AggregateLifecycle.apply(
                    new BadgeProgressEvent.RewardUnlockedEvent(playerId, reward, earnedAt)));
        }
    }
}
