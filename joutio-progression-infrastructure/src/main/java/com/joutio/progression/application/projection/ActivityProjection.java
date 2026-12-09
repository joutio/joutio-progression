package com.joutio.progression.application.projection;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.port.out.ActivityRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Activité journalière (série de jours joués, parties par jour), tirée des fins de partie : duels entre humains
 * seulement, au jour local ({@code app.activity.zone}).
 */
@Component
@ProcessingGroup("activity-projection")
public class ActivityProjection {

    private final ActivityRepositoryPort activities;
    private final ZoneId zone;

    public ActivityProjection(ActivityRepositoryPort activities, ZoneId activityZone) {
        this.activities = activities;
        this.zone = activityZone;
    }

    @EventHandler
    @Transactional
    public void on(GameEvent.GameEndedEvent event) {
        String first = event.player1Id().value();
        String second = event.player2Id().value();
        if (JoutioConstants.SYSTEM_USER_ID.equals(first) || JoutioConstants.SYSTEM_USER_ID.equals(second)) {
            return;
        }
        LocalDate day = event.endedAt().atZone(zone).toLocalDate();
        GameIdentifier gameId = new GameIdentifier(event.gameId().value());
        record(new PlayerIdentifier(first), day, gameId);
        record(new PlayerIdentifier(second), day, gameId);
    }

    private void record(PlayerIdentifier playerId, LocalDate day, GameIdentifier gameId) {
        if (!activities.countGame(playerId, day, gameId)) {
            return;
        }
        DayStreak streak = activities.findStreak(playerId).orElseGet(DayStreak::none);
        activities.saveStreak(playerId, streak.after(day));
    }
}
