package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.MasteryTierReachedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.TitleUnlock;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Déblocages datés : titres thématiques ({@code title_unlock}) et badges ({@code badge_unlock}). Écritures idempotentes
 * qui gardent la date la plus ancienne ; groupe rejouable, qui ne touche à aucune autre table.
 */
@Component
@ProcessingGroup("unlock-projection")
public class UnlockProjection {

    private final UnlockRepositoryPort unlocks;

    public UnlockProjection(UnlockRepositoryPort unlocks) {
        this.unlocks = unlocks;
    }

    /** Titre Fer : toute partie humaine terminée dans le sujet (abandon compris, bot exclu). */
    @EventHandler
    @Transactional
    public void on(TopicProgressChangedEvent event) {
        if (!event.botGame()) {
            unlocks.saveTitle(new TitleUnlock(event.userId(), event.topicId(), MasteryTier.FER, event.changedAt()));
        }
    }

    @EventHandler
    @Transactional
    public void on(MasteryTierReachedEvent event) {
        unlocks.saveTitle(new TitleUnlock(event.userId(), event.topicId(), event.tier(), event.reachedAt()));
    }

    @EventHandler
    @Transactional
    public void on(BadgeEarnedEvent event) {
        unlocks.saveBadge(new BadgeUnlock(event.userId(), event.badge(), event.earnedAt(), event.gameId()));
    }

    @ResetHandler
    @Transactional
    public void reset() {
        unlocks.deleteAll();
    }
}
