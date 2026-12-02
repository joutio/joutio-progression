package com.joutio.progression.domain.command;

import com.joutio.progression.domain.model.BadgeMetric;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

/** Les badges d'un joueur, identifiés par {@code badge-progress:<userId>}. */
public interface BadgeProgressCommand {

    static String badgeProgressId(String userId) {
        return "badge-progress:" + userId;
    }

    /** Compte un duel humain terminé, une fois par partie, puis évalue les badges. */
    record RecordDuelForBadgesCommand(@TargetAggregateIdentifier String badgeProgressId, String userId, String gameId,
                                      String topicId, int xp, int gameScore, boolean won, int fastAnswers,
                                      int imageCorrectAnswers, LocalDate day) implements BadgeProgressCommand {

        public static RecordDuelForBadgesCommand of(String userId, String gameId, String topicId, int xp,
                                                    int gameScore, boolean won, int fastAnswers,
                                                    int imageCorrectAnswers, LocalDate day) {
            return new RecordDuelForBadgesCommand(BadgeProgressCommand.badgeProgressId(userId), userId, gameId,
                    topicId, xp, gameScore, won, fastAnswers, imageCorrectAnswers, day);
        }
    }

    /** Compte un fait hors duel (abonné gagné, défi abouti), une fois par {@code sourceId}, puis évalue les badges. */
    record RecordBadgeCounterCommand(@TargetAggregateIdentifier String badgeProgressId, String userId,
                                     BadgeMetric metric, String sourceId) implements BadgeProgressCommand {

        public static RecordBadgeCounterCommand of(String userId, BadgeMetric metric, String sourceId) {
            return new RecordBadgeCounterCommand(BadgeProgressCommand.badgeProgressId(userId), userId, metric,
                    sourceId);
        }
    }
}
