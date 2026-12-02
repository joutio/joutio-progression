package com.joutio.progression.application.projection;

import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.event.DuelProgressEvent.DuelProgressChangedEvent;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model de la progression en duel ({@code duel_progress}), puis la progression publique émise. */
@Component
@ProcessingGroup("duel-progress-projection")
public class DuelProgressProjection {

    private final DuelProgressRepositoryPort duels;
    private final PlayerLiveViews liveViews;

    public DuelProgressProjection(DuelProgressRepositoryPort duels, PlayerLiveViews liveViews) {
        this.duels = duels;
        this.liveViews = liveViews;
    }

    @EventHandler
    @Transactional
    public void on(DuelProgressChangedEvent event) {
        duels.save(event.userId(), event.progress());
        liveViews.progressionChanged(event.userId());
    }
}
