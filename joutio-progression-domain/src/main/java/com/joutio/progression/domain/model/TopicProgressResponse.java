package com.joutio.progression.domain.model;

/**
 * La progression d'un joueur dans un sujet ({@link com.joutio.progression.domain.query.ProgressionQuery.GetTopicProgressQuery}),
 * émise entière à chaque partie terminée dans ce sujet.
 *
 * @param xp      XP du joueur dans le sujet ; le client en tire le palier de maîtrise
 * @param games   parties humaines du joueur dans le sujet
 * @param version nombre d'événements de {@code TopicProgressAggregate} appliqués (0 : sujet jamais joué)
 */
public record TopicProgressResponse(String userId, String topicId, int xp, int games, long version) {
}
