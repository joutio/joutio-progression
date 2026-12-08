package com.joutio.progression.domain.query;

import java.util.List;

/** Lectures de la progression. */
public interface ProgressionQuery {

    /**
     * La progression en duel du joueur ({@link com.joutio.progression.domain.model.DuelProgress}, Elo de départ à la
     * version -1 avant tout duel humain), puis chaque {@code DuelProgressEvent}. Lue aussi pour préparer une commande
     * (Elo du matchmaking).
     */
    record GetDuelProgressQuery(String userId) implements ProgressionQuery {
    }

    /**
     * Les compteurs et badges acquis du joueur ({@link com.joutio.progression.domain.model.BadgeProgress}, vides à la
     * version -1 avant tout fait compté), puis chaque {@code BadgeProgressEvent}.
     */
    record GetBadgeProgressQuery(String userId) implements ProgressionQuery {
    }

    /**
     * Progressions en duel en lot ({@code List<DuelProgress>}), une par identifiant demandé, Elo de départ pour un
     * joueur sans duel.
     */
    record GetProgressionsByIdsQuery(List<String> userIds) implements ProgressionQuery {
    }

    /**
     * La progression d'un joueur dans un sujet ({@link com.joutio.progression.domain.model.TopicProgress}, 0 XP à la
     * version -1 pour un sujet jamais joué), clé {@code joueur:sujet}, puis chaque {@code TopicProgressEvent}.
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
     * Ce qu'une partie a rapporté à un joueur ({@link com.joutio.progression.domain.model.GameReward}), clé
     * {@code joueur:partie} ; {@code null} tant que rien n'est compté pour ce joueur et cette partie. Puis chaque
     * {@code GameRewardEvent}.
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
