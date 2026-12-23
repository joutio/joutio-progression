package com.joutio.progression.application.projection;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.query.ActivityDay;
import com.joutio.progression.domain.query.ActivityQuery.WatchActivityQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Activité journalière (série de jours joués, parties par jour), tirée des fins de partie : duels entre humains
 * seulement, au jour local ({@code app.activity.zone}). Chaque partie comptée pousse son jour aux veilles du joueur
 * ({@link WatchActivityQuery}).
 */
@Component
@ProcessingGroup("activity-projection")
public class ActivityProjection {

    private final ActivityRepositoryPort activities;
    private final ZoneId zone;
    private final QueryUpdateEmitter emitter;

    public ActivityProjection(ActivityRepositoryPort activities, ZoneId activityZone, QueryUpdateEmitter emitter) {
        this.activities = activities;
        this.zone = activityZone;
        this.emitter = emitter;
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
        for (ActivityDay played : activities.findDays(playerId, day, day)) {
            emitter.emit(WatchActivityQuery.class, query -> query.playerId().equals(playerId), played);
        }
    }
}
