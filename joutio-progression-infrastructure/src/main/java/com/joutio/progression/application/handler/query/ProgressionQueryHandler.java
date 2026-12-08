package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.model.BadgeCollectionResponse;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameXp;
import com.joutio.progression.domain.model.PlayerUnlocks;
import com.joutio.progression.domain.model.TitlesResponse;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.infrastructure.properties.AppProperties;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lectures de la progression : les records tels que les projections les stockent, leurs événements émis par les
 * projections ; valeurs de départ à la version -1 quand le client en a besoin.
 */
@Component
public class ProgressionQueryHandler {

    private final DuelProgressRepositoryPort duels;
    private final TopicProgressRepositoryPort topics;
    private final BadgeProgressRepositoryPort badges;
    private final GameRewardRepositoryPort gameRewards;
    private final UnlockRepositoryPort unlocks;
    private final ZoneId zone;

    public ProgressionQueryHandler(DuelProgressRepositoryPort duels, TopicProgressRepositoryPort topics,
                                   BadgeProgressRepositoryPort badges, GameRewardRepositoryPort gameRewards,
                                   UnlockRepositoryPort unlocks, AppProperties properties) {
        this.duels = duels;
        this.topics = topics;
        this.badges = badges;
        this.gameRewards = gameRewards;
        this.unlocks = unlocks;
        this.zone = ZoneId.of(properties.activity().zone());
    }

    /** Elo de départ à la version -1 avant tout duel humain. */
    @QueryHandler
    public DuelProgress handle(ProgressionQuery.GetDuelProgressQuery query) {
        return handle(new ProgressionQuery.GetProgressionsByIdsQuery(List.of(query.userId()))).getFirst();
    }

    @QueryHandler
    public List<DuelProgress> handle(ProgressionQuery.GetProgressionsByIdsQuery query) {
        Map<String, DuelProgress> byId = duels.findAll(query.userIds());
        return query.userIds().stream()
                .map(userId -> byId.getOrDefault(userId, DuelProgress.initial(userId)))
                .toList();
    }

    /** Aucun fait compté : compteurs vides à la version -1. */
    @QueryHandler
    public BadgeProgress handle(ProgressionQuery.GetBadgeProgressQuery query) {
        return badges.find(query.userId()).orElseGet(() -> BadgeProgress.initial(query.userId()));
    }

    /** Un sujet jamais joué : 0 XP, version -1. */
    @QueryHandler
    public TopicProgress handle(ProgressionQuery.GetTopicProgressQuery query) {
        return topics.find(query.userId(), query.topicId())
                .orElseGet(() -> TopicProgress.initial(query.userId(), query.topicId()));
    }

    /** {@code null} tant que rien n'est compté pour ce joueur et cette partie. */
    @QueryHandler
    public @Nullable GameReward handle(ProgressionQuery.GetGameRewardQuery query) {
        return gameRewards.find(query.userId(), query.gameId()).orElse(null);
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
        BadgeProgress progress = badges.find(query.userId()).orElseGet(() -> BadgeProgress.initial(query.userId()));
        return BadgeCollectionResponse.of(progress, unlocks.findByUserId(query.userId()).badges(), LocalDate.now(zone));
    }
}
