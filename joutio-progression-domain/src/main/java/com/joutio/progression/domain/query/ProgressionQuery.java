package com.joutio.progression.domain.query;

import java.util.List;

/** Lectures de la progression. */
public interface ProgressionQuery {

    /**
     * La progression publique du joueur ({@link com.joutio.progression.domain.model.ProgressionResponse}), puis sa
     * valeur entière à chaque écriture.
     */
    record GetPlayerProgressionQuery(String userId) implements ProgressionQuery {
    }

    /** Progressions publiques en lot ({@code List<ProgressionResponse>}), une par identifiant demandé. */
    record GetProgressionsByIdsQuery(List<String> userIds) implements ProgressionQuery {
    }

    /**
     * La progression d'un joueur dans un sujet ({@link com.joutio.progression.domain.model.TopicProgressResponse}), clé
     * {@code joueur:sujet}, puis la valeur entière à chaque partie terminée dans ce sujet.
     */
    record GetTopicProgressQuery(String key) implements ProgressionQuery {

        public static String key(String userId, String topicId) {
            return userId + ":" + topicId;
        }

        public String userId() {
            int separator = key.indexOf(':');
            return separator < 0 ? key : key.substring(0, separator);
        }

        public String topicId() {
            int separator = key.indexOf(':');
            return separator < 0 ? "" : key.substring(separator + 1);
        }
    }

    /** Sujets joués ({@code List<TopicProgress>}), parties décroissantes puis XP : donut « Sujets joués » du profil. */
    record GetTopicProgressionsQuery(String userId) implements ProgressionQuery {
    }

    /** XP et Elo attribués pour une liste de parties ({@code List<GameXp>}, historique). */
    record GetGamesXpQuery(String userId, List<String> gameIds) implements ProgressionQuery {
    }

    /**
     * Récompense d'un duel vue par l'un de ses joueurs ({@link com.joutio.progression.domain.model.GameRewardResponse}),
     * clé {@code lecteur:partie} ; {@code null} si ce joueur n'a pas (encore) été récompensé pour cette partie, ou n'y a
     * pas joué. Puis la valeur entière à chaque écriture qui la change.
     */
    record GetGameRewardQuery(String key) implements ProgressionQuery {

        public static String key(String userId, String gameId) {
            return userId + ":" + gameId;
        }

        public String userId() {
            int separator = key.indexOf(':');
            return separator < 0 ? key : key.substring(0, separator);
        }

        public String gameId() {
            int separator = key.indexOf(':');
            return separator < 0 ? "" : key.substring(separator + 1);
        }
    }

    /** Déblocages datés d'un joueur, titres thématiques et badges ({@code PlayerUnlocks}). */
    record GetUnlocksQuery(String userId) implements ProgressionQuery {
    }

    /** Titres débloqués ({@link com.joutio.progression.domain.model.TitlesResponse}). */
    record GetTitlesQuery(String userId) implements ProgressionQuery {
    }

    /** Collection de badges, catalogue complet ({@link com.joutio.progression.domain.model.BadgeCollectionResponse}). */
    record GetBadgeCollectionQuery(String userId) implements ProgressionQuery {
    }
}
