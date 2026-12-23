package com.joutio.progression.domain.query;

import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.BadgeCounters;
import com.joutio.progression.domain.model.EarnedBadges;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * Les compteurs des badges d'un joueur et ses badges acquis ({@code GetBadgeProgressQuery}), construits par la
 * projection depuis leurs faits.
 *
 * @param version séquence du dernier fait appliqué (-1 : rien de compté)
 */
@QueryModel
public record BadgeProgress(PlayerIdentifier playerId, BadgeCounters counters, EarnedBadges badges, long version) {

    public static BadgeProgress initial(PlayerIdentifier playerId) {
        return new BadgeProgress(playerId, BadgeCounters.none(), EarnedBadges.none(), -1);
    }

    public BadgeProgress apply(BadgeProgressEvent event, long sequence) {
        return switch (event) {
            case BadgeProgressEvent.DuelCountedEvent duel -> {
                BadgeCounters counted = counters.afterDuel(duel.topicId(), duel.performance(), duel.day());
                yield new BadgeProgress(playerId, counted, badges, sequence);
            }
            case BadgeProgressEvent.FollowerCountedEvent follower ->
                    new BadgeProgress(playerId, counters.afterFollower(), badges, sequence);
            case BadgeProgressEvent.ChallengeCountedEvent challenge ->
                    new BadgeProgress(playerId, counters.afterChallenge(), badges, sequence);
            case BadgeProgressEvent.BadgeEarnedEvent earned ->
                    new BadgeProgress(playerId, counters, badges.with(earned.badge()), sequence);
            case BadgeProgressEvent.RewardUnlockedEvent ignored ->
                    new BadgeProgress(playerId, counters, badges, sequence);
        };
    }
}
