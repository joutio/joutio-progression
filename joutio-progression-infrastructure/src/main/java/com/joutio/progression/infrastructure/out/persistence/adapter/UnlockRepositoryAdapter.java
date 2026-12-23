package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.microservice.core.domain.model.search.FilterOperator;
import com.joutio.microservice.core.domain.model.search.SortDirection;
import com.joutio.microservice.core.infrastructure.adapter.AnnotationSearchableEntity;
import com.joutio.microservice.core.infrastructure.adapter.JpaSearchAdapter;
import com.joutio.microservice.core.infrastructure.in.api.request.FilterRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.SortRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.query.BadgeUnlock;
import com.joutio.progression.domain.query.PlayerUnlocks;
import com.joutio.progression.domain.query.TitleUnlock;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeUnlockJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeUnlockKey;
import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockKey;
import com.joutio.progression.infrastructure.out.persistence.repository.BadgeUnlockJpaRepository;
import com.joutio.progression.infrastructure.out.persistence.repository.TitleUnlockJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Déblocages datés : la date la plus ancienne est gardée. */
@Component
@SecondaryAdapter
public class UnlockRepositoryAdapter implements UnlockRepositoryPort {

    private static final List<SortRequest> MOST_RECENT_FIRST =
            List.of(new SortRequest("unlockedAt", SortDirection.DESC), new SortRequest("topicId", SortDirection.ASC));

    private final TitleUnlockJpaRepository titles;
    private final BadgeUnlockJpaRepository badges;
    private final JpaSearchAdapter<TitleUnlockJpaEntity> titleSearch;

    public UnlockRepositoryAdapter(TitleUnlockJpaRepository titles, BadgeUnlockJpaRepository badges) {
        this.titles = titles;
        this.badges = badges;
        this.titleSearch = new JpaSearchAdapter<>(titles, new AnnotationSearchableEntity(TitleUnlockJpaEntity.class),
                MOST_RECENT_FIRST);
    }

    /** Plus récents d'abord, puis palier le plus haut, puis sujet. */
    private static final Comparator<TitleUnlock> TITLE_ORDER =
            Comparator.comparing(TitleUnlock::unlockedAt).reversed()
                    .thenComparing(Comparator.comparing(TitleUnlock::tier).reversed())
                    .thenComparing(unlock -> unlock.topicId().value());

    private static final Comparator<BadgeUnlock> BADGE_ORDER =
            Comparator.comparing(BadgeUnlock::earnedAt).reversed()
                    .thenComparing(BadgeUnlock::badge);

    @Override
    @Transactional
    public void saveTitle(TitleUnlock unlock) {
        TitleUnlockKey key = new TitleUnlockKey(unlock.playerId().value(), unlock.topicId().value(), unlock.tier());
        TitleUnlockJpaEntity entity = titles.findById(key).orElseGet(() -> newTitle(unlock));
        if (unlock.unlockedAt().isBefore(entity.getUnlockedAt())) {
            entity.setUnlockedAt(unlock.unlockedAt());
        }
        titles.save(entity);
    }

    @Override
    @Transactional
    public void saveBadge(BadgeUnlock unlock) {
        BadgeUnlockKey key = new BadgeUnlockKey(unlock.playerId().value(), unlock.badge());
        BadgeUnlockJpaEntity entity = badges.findById(key).orElseGet(() -> newBadge(unlock));
        if (unlock.earnedAt().isBefore(entity.getEarnedAt())) {
            entity.setEarnedAt(unlock.earnedAt());
        }
        if (entity.getGameId() == null && unlock.gameId() != null) {
            entity.setGameId(unlock.gameId().value());
        }
        badges.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerUnlocks findByPlayerId(PlayerIdentifier playerId) {
        List<TitleUnlock> unlockedTitles = titles.findByPlayerId(playerId.value()).stream()
                .map(UnlockRepositoryAdapter::toDomain)
                .sorted(TITLE_ORDER)
                .toList();
        List<BadgeUnlock> earnedBadges = badges.findByPlayerId(playerId.value()).stream()
                .map(UnlockRepositoryAdapter::toDomain)
                .sorted(BADGE_ORDER)
                .toList();
        return new PlayerUnlocks(playerId, unlockedTitles, earnedBadges);
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResponse<TitleUnlock> searchTitles(PlayerIdentifier playerId, SearchRequest request) {
        return titleSearch.findAll(ofPlayer(playerId, request)).map(UnlockRepositoryAdapter::toDomain);
    }

    /** La recherche, restreinte au joueur. */
    private static SearchRequest ofPlayer(PlayerIdentifier playerId, SearchRequest request) {
        List<FilterRequest> filters = new ArrayList<>();
        if (request.filters() != null) {
            filters.addAll(request.filters());
        }
        filters.add(new FilterRequest("playerId", FilterOperator.EQUALS, playerId.value(), null, null));
        return new SearchRequest(request.query(), filters, request.sorts(), request.page());
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        titles.deleteByPlayerId(playerId.value());
        badges.deleteByPlayerId(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        titles.deleteAllInBatch();
        badges.deleteAllInBatch();
    }

    private static TitleUnlockJpaEntity newTitle(TitleUnlock unlock) {
        TitleUnlockJpaEntity entity = new TitleUnlockJpaEntity();
        entity.setPlayerId(unlock.playerId().value());
        entity.setTopicId(unlock.topicId().value());
        entity.setTier(unlock.tier());
        entity.setUnlockedAt(unlock.unlockedAt());
        return entity;
    }

    private static BadgeUnlockJpaEntity newBadge(BadgeUnlock unlock) {
        BadgeUnlockJpaEntity entity = new BadgeUnlockJpaEntity();
        entity.setPlayerId(unlock.playerId().value());
        entity.setBadge(unlock.badge());
        entity.setEarnedAt(unlock.earnedAt());
        return entity;
    }

    private static TitleUnlock toDomain(TitleUnlockJpaEntity entity) {
        return new TitleUnlock(
                new PlayerIdentifier(entity.getPlayerId()),
                new TopicIdentifier(entity.getTopicId()),
                entity.getTier(),
                entity.getUnlockedAt());
    }

    private static BadgeUnlock toDomain(BadgeUnlockJpaEntity entity) {
        GameIdentifier gameId = null;
        if (entity.getGameId() != null) {
            gameId = new GameIdentifier(entity.getGameId());
        }
        return new BadgeUnlock(
                new PlayerIdentifier(entity.getPlayerId()),
                entity.getBadge(),
                entity.getEarnedAt(),
                gameId);
    }
}
