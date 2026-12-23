package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.query.BadgeUnlock;
import com.joutio.progression.domain.query.TitleUnlock;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import com.joutio.progression.domain.query.ProgressionQuery.WatchTitlesQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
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
    private final QueryUpdateEmitter emitter;

    public UnlockProjection(UnlockRepositoryPort unlocks, QueryUpdateEmitter emitter) {
        this.unlocks = unlocks;
        this.emitter = emitter;
    }

    /** Le titre est daté, puis poussé à la veille des titres de son joueur. */
    @EventHandler
    @Transactional
    public void on(TopicProgressEvent.MasteryTierReachedEvent event) {
        TitleUnlock unlock = new TitleUnlock(event.playerId(), event.topicId(), event.tier(), event.reachedAt());
        unlocks.saveTitle(unlock);
        emitter.emit(WatchTitlesQuery.class, query -> query.playerId().equals(event.playerId()), unlock);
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
