package com.joutio.progression.application.handler.query;

import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.progression.application.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.application.port.out.GameRewardRepositoryPort;
import com.joutio.progression.application.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.TopicXpTally;
import com.joutio.progression.domain.query.BadgeCollection;
import com.joutio.progression.domain.query.BadgeProgress;
import com.joutio.progression.domain.query.DuelProgress;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.GameXp;
import com.joutio.progression.domain.query.TitleUnlock;
import com.joutio.progression.domain.query.PlayerUnlocks;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TopicProgress;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Lectures de la progression : les records tels que les projections les stockent ; valeurs de départ à la version -1
 * quand le client en a besoin.
 */
@Component
public class ProgressionQueryHandler {

    private final DuelProgressRepositoryPort duels;
    private final TopicProgressRepositoryPort topics;
    private final BadgeProgressRepositoryPort badges;
    private final GameRewardRepositoryPort gameRewards;
    private final UnlockRepositoryPort unlocks;
    private final ZoneId zone;

    public ProgressionQueryHandler(DuelProgressRepositoryPort duels,
                                   TopicProgressRepositoryPort topics,
                                   BadgeProgressRepositoryPort badges,
                                   GameRewardRepositoryPort gameRewards,
                                   UnlockRepositoryPort unlocks,
                                   ZoneId activityZone) {
        this.duels = duels;
        this.topics = topics;
        this.badges = badges;
        this.gameRewards = gameRewards;
        this.unlocks = unlocks;
        this.zone = activityZone;
    }

    @QueryHandler
    public DuelProgress handle(ProgressionQuery.GetDuelProgressQuery query) {
        return duels.find(query.playerId()).orElseGet(() -> DuelProgress.initial(query.playerId()));
    }

    @QueryHandler
    public BadgeProgress handle(ProgressionQuery.GetBadgeProgressQuery query) {
        return badges.find(query.playerId()).orElseGet(() -> BadgeProgress.initial(query.playerId()));
    }

    @QueryHandler
    public TopicProgress handle(ProgressionQuery.GetTopicProgressQuery query) {
        return topics.find(query.playerId(), query.topicId())
                .orElseGet(() -> TopicProgress.initial(query.playerId(), query.topicId()));
    }

    /** {@code null} tant que rien n'est compté pour ce joueur et cette partie. */
    @QueryHandler
    public @Nullable GameReward handle(ProgressionQuery.GetGameRewardQuery query) {
        return gameRewards.find(query.playerId(), query.gameId()).orElse(null);
    }

    /** Veille : aucune valeur initiale, seuls les changements suivants sont poussés. */
    @QueryHandler
    public @Nullable GameReward handle(ProgressionQuery.WatchGameRewardsQuery query) {
        return null;
    }

    @QueryHandler
    public SearchResponse<TopicProgress> handle(ProgressionQuery.SearchTopicProgressQuery query) {
        return topics.search(query.playerId(), query.request());
    }

    @QueryHandler
    public List<GameXp> handle(ProgressionQuery.GetGamesXpQuery query) {
        return gameRewards.findGameXp(query.playerId(), query.gameIds());
    }

    /** Veille : aucune valeur initiale, seuls les titres débloqués ensuite sont poussés. */
    @QueryHandler
    public @Nullable TitleUnlock handle(ProgressionQuery.WatchTitlesQuery query) {
        return null;
    }

    @QueryHandler
    public SearchResponse<TitleUnlock> handle(ProgressionQuery.SearchTitlesQuery query) {
        return unlocks.searchTitles(query.playerId(), query.request());
    }

    @QueryHandler
    public BadgeCollection handle(ProgressionQuery.GetBadgeCollectionQuery query) {
        BadgeProgress progress = badges.find(query.playerId())
                .orElseGet(() -> BadgeProgress.initial(query.playerId()));
        return BadgeCollection.of(progress, unlocks.findByPlayerId(query.playerId()).badges(), LocalDate.now(zone));
    }
}
