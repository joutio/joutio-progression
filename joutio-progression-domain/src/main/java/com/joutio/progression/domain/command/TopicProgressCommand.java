package com.joutio.progression.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** La progression d'un joueur dans un sujet, identifiée par {@code topic-progress:<userId>:<topicId>}. */
public interface TopicProgressCommand {

    static String topicProgressId(String userId, String topicId) {
        return "topic-progress:" + userId + ":" + topicId;
    }

    /** Attribue l'XP d'une partie terminée, une fois par partie ; un entraînement contre le bot vaut 0 XP. */
    record AwardTopicXpCommand(@TargetAggregateIdentifier String topicProgressId, String userId, String topicId,
                               String gameId, int gameScore, boolean won, boolean botGame)
            implements TopicProgressCommand {

        public static AwardTopicXpCommand of(String userId, String topicId, String gameId, int gameScore, boolean won,
                                             boolean botGame) {
            return new AwardTopicXpCommand(TopicProgressCommand.topicProgressId(userId, topicId), userId, topicId,
                    gameId, gameScore, won, botGame);
        }
    }
}
