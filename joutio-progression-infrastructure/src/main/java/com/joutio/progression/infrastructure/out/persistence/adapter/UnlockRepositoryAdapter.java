package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.PlayerUnlocks;
import com.joutio.progression.domain.model.TitleUnlock;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeUnlockEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.TitleUnlockEntity;
import com.joutio.progression.infrastructure.out.persistence.repository.BadgeUnlockJpaRepository;
import com.joutio.progression.infrastructure.out.persistence.repository.TitleUnlockJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class UnlockRepositoryAdapter implements UnlockRepositoryPort {

    /** Plus récents d'abord, puis palier le plus haut, puis sujet (ordre stable). */
    private static final Comparator<TitleUnlock> TITLE_ORDER =
            Comparator.comparing(TitleUnlock::unlockedAt).reversed()
                    .thenComparing(Comparator.comparing(TitleUnlock::tier).reversed())
                    .thenComparing(TitleUnlock::topicId);

    private static final Comparator<BadgeUnlock> BADGE_ORDER =
            Comparator.comparing(BadgeUnlock::earnedAt).reversed()
                    .thenComparing(BadgeUnlock::badge);

    private final TitleUnlockJpaRepository titleRepository;
    private final BadgeUnlockJpaRepository badgeRepository;

    public UnlockRepositoryAdapter(TitleUnlockJpaRepository titleRepository,
                                   BadgeUnlockJpaRepository badgeRepository) {
        this.titleRepository = titleRepository;
        this.badgeRepository = badgeRepository;
    }

    @Override
    public void saveTitle(TitleUnlock unlock) {
        titleRepository.upsert(unlock.userId(), unlock.topicId(), unlock.tier().name(),
                unlock.unlockedAt());
    }

    @Override
    public void saveBadge(BadgeUnlock unlock) {
        badgeRepository.upsert(unlock.userId(), unlock.badge().name(), unlock.earnedAt(),
                unlock.gameId());
    }

    @Override
    public PlayerUnlocks findByUserId(String userId) {
        List<String> ids = List.of(userId);
        return new PlayerUnlocks(userId,
                titleRepository.findByUserIdIn(ids).stream().map(UnlockRepositoryAdapter::toDomain)
                        .sorted(TITLE_ORDER).toList(),
                badgeRepository.findByUserIdIn(ids).stream().map(UnlockRepositoryAdapter::toDomain)
                        .sorted(BADGE_ORDER).toList());
    }

    @Override
    public void deleteAll() {
        titleRepository.deleteAllInBatch();
        badgeRepository.deleteAllInBatch();
    }

    private static TitleUnlock toDomain(TitleUnlockEntity entity) {
        return new TitleUnlock(entity.getUserId(), entity.getTopicId(), entity.getTier(),
                entity.getUnlockedAt());
    }

    private static BadgeUnlock toDomain(BadgeUnlockEntity entity) {
        return new BadgeUnlock(entity.getUserId(), entity.getBadge(), entity.getEarnedAt(),
                entity.getGameId());
    }
}
