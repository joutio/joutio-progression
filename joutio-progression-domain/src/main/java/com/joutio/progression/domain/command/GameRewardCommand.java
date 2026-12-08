package com.joutio.progression.domain.command;

import com.joutio.progression.domain.model.Badge;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Ce qu'une partie rapporte à un joueur ({@code GameRewardAggregate}, {@code game-reward:<userId>:<gameId>}). Chaque
 * commande nomme sa source (l'XP, le duel, un badge) : la rejouer ne compte rien deux fois.
 */
public sealed interface GameRewardCommand {

    String gameRewardId();

    static String gameRewardId(String userId, String gameId) {
        return "game-reward:" + userId + ":" + gameId;
    }

    /** L'XP de la partie dans son sujet ({@code TopicProgressChangedEvent}). */
    record RecordGameXpCommand(@TargetAggregateIdentifier String gameRewardId, String userId, String gameId,
                               int gameXp, int gameScore, boolean botGame, int topicXp) implements GameRewardCommand {

        public static RecordGameXpCommand of(String userId, String gameId, int gameXp, int gameScore, boolean botGame,
                                             int topicXp) {
            return new RecordGameXpCommand(GameRewardCommand.gameRewardId(userId, gameId), userId, gameId, gameXp,
                    gameScore, botGame, topicXp);
        }
    }

    /** Le duel compté ({@code DuelProgressChangedEvent}) : Elo après la partie et cumuls du joueur. */
    record RecordGameDuelCommand(@TargetAggregateIdentifier String gameRewardId, String userId, String gameId,
                                 int rating, int eloDelta, boolean rated, int peakRating, int ratedGames)
            implements GameRewardCommand {

        public static RecordGameDuelCommand of(String userId, String gameId, int rating, int eloDelta, boolean rated,
                                               int peakRating, int ratedGames) {
            return new RecordGameDuelCommand(GameRewardCommand.gameRewardId(userId, gameId), userId, gameId, rating,
                    eloDelta, rated, peakRating, ratedGames);
        }
    }

    /** Un badge débloqué par la partie ({@code BadgeEarnedEvent} portant son {@code gameId}). */
    record RecordGameBadgeCommand(@TargetAggregateIdentifier String gameRewardId, String userId, String gameId,
                                  Badge badge) implements GameRewardCommand {

        public static RecordGameBadgeCommand of(String userId, String gameId, Badge badge) {
            return new RecordGameBadgeCommand(GameRewardCommand.gameRewardId(userId, gameId), userId, gameId, badge);
        }
    }
}
