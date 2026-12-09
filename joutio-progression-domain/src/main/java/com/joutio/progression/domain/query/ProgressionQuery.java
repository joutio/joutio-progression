package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import java.util.List;

/** Lectures de la progression. */
public interface ProgressionQuery {

    /** La progression en duel ({@link DuelProgress}), puis chaque {@code DuelProgressEvent}. */
    record GetDuelProgressQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Les compteurs et badges ({@link BadgeProgress}), puis chaque {@code BadgeProgressEvent}. */
    record GetBadgeProgressQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Progressions en duel en lot ({@code List<DuelProgress>}), une par joueur demandé. */
    record GetProgressionsByIdsQuery(List<PlayerIdentifier> playerIds) implements ProgressionQuery {
    }

    /** La progression dans un sujet ({@link TopicProgress}), puis chaque {@code TopicProgressEvent}. */
    record GetTopicProgressQuery(PlayerIdentifier playerId, TopicIdentifier topicId) implements ProgressionQuery {
    }

    /** Sujets joués ({@code List<TopicProgress>}), parties décroissantes puis XP. */
    record GetTopicProgressionsQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** XP et Elo d'une liste de parties ({@code List<GameXp>}, historique). */
    record GetGamesXpQuery(PlayerIdentifier playerId, List<GameIdentifier> gameIds) implements ProgressionQuery {
    }

    /**
     * Ce qu'un duel entre humains a rapporté à un joueur ({@link GameReward}), {@code null} tant que rien n'est compté
     * (et pour un entraînement), puis chaque
     * {@code GameRewardUpdatedEvent}.
     */
    record GetGameRewardQuery(PlayerIdentifier playerId, GameIdentifier gameId) implements ProgressionQuery {
    }

    /** Déblocages datés ({@link PlayerUnlocks}). */
    record GetUnlocksQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Titres débloqués ({@link PlayerTitles}). */
    record GetTitlesQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }

    /** Collection de badges, catalogue complet ({@link BadgeCollection}). */
    record GetBadgeCollectionQuery(PlayerIdentifier playerId) implements ProgressionQuery {
    }
}
