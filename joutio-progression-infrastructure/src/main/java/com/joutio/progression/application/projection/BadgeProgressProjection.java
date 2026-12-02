package com.joutio.progression.application.projection;

import com.joutio.progression.application.service.PlayerLiveViews;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeProgressChangedEvent;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Read model des compteurs et badges ({@code badge_progress}), puis la progression publique émise. */
@Component
@ProcessingGroup("badge-progress-projection")
public class BadgeProgressProjection {

    private final BadgeProgressRepositoryPort badges;
    private final PlayerLiveViews liveViews;

    public BadgeProgressProjection(BadgeProgressRepositoryPort badges, PlayerLiveViews liveViews) {
        this.badges = badges;
        this.liveViews = liveViews;
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressChangedEvent event) {
        badges.save(event.userId(), event.progress());
        liveViews.progressionChanged(event.userId());
    }
}
