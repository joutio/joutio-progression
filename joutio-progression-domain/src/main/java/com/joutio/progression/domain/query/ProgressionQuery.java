package com.joutio.progression.domain.query;

import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import java.util.List;

/** Lectures de la progression. */
public interface ProgressionQuery {

    /** La progression en duel ({@link DuelProgress}), puis sa valeur à chaque changement. */
    record GetDuelProgressQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Les compteurs et badges ({@link BadgeProgress}), puis sa valeur à chaque changement. */
    record GetBadgeProgressQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** La progression dans un sujet ({@link TopicProgress}), puis sa valeur à chaque changement. */
    record GetTopicProgressQuery(PlayerIdentifier playerId, TopicIdentifier topicId) implements ProgressionQuery {
    }

    /**
     * Les sujets joués du joueur ({@code SearchResponse<TopicProgress>}), par la recherche du SDK. Tris : {@code games},
     * {@code xp} ; par défaut, parties puis XP décroissantes.
     */
    record SearchTopicProgressQuery(PlayerIdentifier playerId, SearchRequest request) implements ProgressionQuery {
    }

    /** XP et Elo d'une liste de parties ({@code List<GameXp>}, historique). */
    record GetGamesXpQuery(PlayerIdentifier playerId, List<GameIdentifier> gameIds) implements ProgressionQuery {
    }

    /**
     * Ce qu'un duel entre humains a rapporté à un joueur ({@link GameReward}), {@code null} tant que rien n'est compté
     * (et pour un entraînement), puis sa valeur à chaque changement.
     */
    record GetGameRewardQuery(PlayerIdentifier playerId, GameIdentifier gameId) implements ProgressionQuery {
    }

    /**
     * Veille des récompenses des duels du joueur : aucune valeur initiale ({@code null}), puis chaque récompense qui
     * change ({@link GameReward}) : la sienne (XP, duel, badge), et celle de son adversaire quand son duel est compté
     * (l'Elo de l'adversaire après le duel).
     */
    record WatchGameRewardsQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /**
     * Les titres débloqués du joueur ({@code SearchResponse<TitleUnlock>}), à plat, par la recherche du SDK. Filtre :
     * {@code tier} ({@code EQUALS}, {@code IN}). Tri : {@code unlockedAt} ; par défaut, plus récents d'abord, puis
     * palier le plus haut.
     */
    record SearchTitlesQuery(PlayerIdentifier playerId, SearchRequest request) implements ProgressionQuery {
    }

    /**
     * Veille des titres du joueur : aucune valeur initiale ({@code null}), puis chaque titre débloqué
     * ({@link TitleUnlock}).
     */
    record WatchTitlesQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Collection de badges, catalogue complet ({@link BadgeCollection}). */
    record GetBadgeCollectionQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }
}
