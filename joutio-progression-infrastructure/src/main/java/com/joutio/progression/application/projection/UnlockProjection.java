package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.BadgeUnlock;
import com.joutio.progression.domain.query.TitleUnlock;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Déblocages datés : titres thématiques et badges. Écritures idempotentes qui gardent la date la plus ancienne ; groupe
 * rejouable, qui ne touche à aucune autre table.
 */
@Component
@ProcessingGroup("unlock-projection")
public class UnlockProjection {

    private final UnlockRepositoryPort unlocks;

    public UnlockProjection(UnlockRepositoryPort unlocks) {
        this.unlocks = unlocks;
    }

    /** Titre Fer : tout duel entre humains terminé dans le sujet (abandon compris). */
    @EventHandler
    @Transactional
    public void on(TopicProgressEvent.TopicXpAwardedEvent event) {
        unlocks.saveTitle(new TitleUnlock(event.playerId(), event.topicId(), MasteryTier.FER, event.awardedAt()));
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressEvent.MasteryTierReachedEvent event) {
        unlocks.saveTitle(new TitleUnlock(event.playerId(), event.topicId(), event.tier(), event.reachedAt()));
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressEvent.BadgeEarnedEvent event) {
        unlocks.saveBadge(new BadgeUnlock(event.playerId(), event.badge(), event.earnedAt(), event.gameId()));
    }

    @ResetHandler
    @Transactional
    public void reset() {
        unlocks.deleteAll();
    }
}
