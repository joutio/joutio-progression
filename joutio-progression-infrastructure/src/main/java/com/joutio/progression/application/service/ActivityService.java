package com.joutio.progression.application.service;

import com.joutio.progression.application.port.in.GetActivityUseCase;
import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.query.Activity;
import com.joutio.progression.domain.query.ActivityDay;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** Activité journalière d'un joueur : série courante et record, détail des jours joués. */
@Service
@Component
public class ActivityService implements GetActivityUseCase {

    private final ActivityRepositoryPort activities;
    private final ZoneId zone;

    public ActivityService(ActivityRepositoryPort activities, ZoneId activityZone) {
        this.activities = activities;
        this.zone = activityZone;
    }

    @Override
    public Activity get(PlayerIdentifier playerId, LocalDate from, LocalDate to) {
        DayStreak streak = activities.findStreak(playerId).orElseGet(DayStreak::none);
        List<ActivityDay> days = activities.findDays(playerId, from, to);
        // La série n'est écrite qu'à la fin d'un duel : interrompue, elle doit tout de même apparaître à zéro.
        return new Activity(
                playerId,
                streak.currentAt(LocalDate.now(zone)),
                streak.longestStreak(),
                streak.lastActiveDay(),
                days.size(),
                days);
    }
}
