package com.joutio.progression.application.handler.query;

import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.model.BadgeCollectionResponse;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.GameXp;
import com.joutio.progression.domain.model.PlayerUnlocks;
import com.joutio.progression.domain.model.ProgressionResponse;
import com.joutio.progression.domain.model.TitlesResponse;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.model.TopicProgressResponse;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.infrastructure.properties.AppProperties;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Lectures de la progression ; les ressources sont émises par les projections et {@link PlayerLiveViews}. */
@Component
public class ProgressionQueryHandler {

    private final PlayerLiveViews liveViews;
    private final TopicProgressRepositoryPort topics;
    private final BadgeProgressRepositoryPort badges;
    private final GameRewardRepositoryPort gameRewards;
    private final UnlockRepositoryPort unlocks;
    private final ZoneId zone;

    public ProgressionQueryHandler(PlayerLiveViews liveViews, TopicProgressRepositoryPort topics,
                                   BadgeProgressRepositoryPort badges, GameRewardRepositoryPort gameRewards,
                                   UnlockRepositoryPort unlocks, AppProperties properties) {
        this.liveViews = liveViews;
        this.topics = topics;
        this.badges = badges;
        this.gameRewards = gameRewards;
        this.unlocks = unlocks;
        this.zone = ZoneId.of(properties.activity().zone());
    }

    @QueryHandler
    public ProgressionResponse handle(ProgressionQuery.GetPlayerProgressionQuery query) {
        return liveViews.progression(query.userId());
    }

    @QueryHandler
    public List<ProgressionResponse> handle(ProgressionQuery.GetProgressionsByIdsQuery query) {
        return liveViews.progressions(query.userIds());
    }

    /** Un sujet jamais joué : 0 XP, version 0. */
    @QueryHandler
    public TopicProgressResponse handle(ProgressionQuery.GetTopicProgressQuery query) {
        return topics.find(query.userId(), query.topicId())
                .orElseGet(() -> new TopicProgressResponse(query.userId(), query.topicId(), 0, 0, 0));
    }

    /** Parties humaines décroissantes, puis XP décroissante, puis sujet. */
    @QueryHandler
    public List<TopicProgress> handle(ProgressionQuery.GetTopicProgressionsQuery query) {
        return topics.findAll(query.userId()).stream()
                .sorted(Comparator.comparingInt(TopicProgress::games).reversed()
                        .thenComparing(Comparator.comparingInt(TopicProgress::xp).reversed())
                        .thenComparing(TopicProgress::topicId))
                .toList();
    }

    @QueryHandler
    public List<GameXp> handle(ProgressionQuery.GetGamesXpQuery query) {
        return gameRewards.findGameXp(query.userId(), query.gameIds());
    }

    @QueryHandler
    public PlayerUnlocks handle(ProgressionQuery.GetUnlocksQuery query) {
        return unlocks.findByUserId(query.userId());
    }

    @QueryHandler
    public TitlesResponse handle(ProgressionQuery.GetTitlesQuery query) {
        Map<String, Integer> xpByTopic = topics.findAll(query.userId()).stream()
                .collect(Collectors.toMap(TopicProgress::topicId, TopicProgress::xp));
        return TitlesResponse.of(unlocks.findByUserId(query.userId()).titles(), xpByTopic);
    }

    @QueryHandler
    public BadgeCollectionResponse handle(ProgressionQuery.GetBadgeCollectionQuery query) {
        BadgeProgress progress = badges.findAll(List.of(query.userId()))
                .getOrDefault(query.userId(), BadgeProgress.initial());
        return BadgeCollectionResponse.of(progress, unlocks.findByUserId(query.userId()).badges(), LocalDate.now(zone));
    }
}
