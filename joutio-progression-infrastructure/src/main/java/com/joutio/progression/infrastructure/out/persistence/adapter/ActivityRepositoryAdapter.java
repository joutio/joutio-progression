package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.query.ActivityDay;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayGameJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayGameKey;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityDayJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.ActivityJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.repository.ActivityDayGameJpaRepository;
import com.joutio.progression.infrastructure.out.persistence.repository.ActivityDayJpaRepository;
import com.joutio.progression.infrastructure.out.persistence.repository.ActivityJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Activité journalière. */
@Component
@SecondaryAdapter
public class ActivityRepositoryAdapter implements ActivityRepositoryPort {

    private final ActivityJpaRepository activities;
    private final ActivityDayJpaRepository days;
    private final ActivityDayGameJpaRepository countedGames;

    public ActivityRepositoryAdapter(ActivityJpaRepository activities, ActivityDayJpaRepository days, ActivityDayGameJpaRepository countedGames) {
        this.activities = activities;
        this.days = days;
        this.countedGames = countedGames;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DayStreak> findStreak(PlayerIdentifier playerId) {
        return activities.findById(playerId.value())
                .map(entity -> new DayStreak(
                        entity.getCurrentStreak(),
                        entity.getLongestStreak(),
                        entity.getLastActiveDate()));
    }

    @Override
    @Transactional
    public void saveStreak(PlayerIdentifier playerId, DayStreak streak) {
        ActivityJpaEntity entity = new ActivityJpaEntity();
        entity.setPlayerId(playerId.value());
        entity.setCurrentStreak(streak.currentStreak());
        entity.setLongestStreak(streak.longestStreak());
        entity.setLastActiveDate(streak.lastActiveDay());
        activities.save(entity);
    }

    @Override
    @Transactional
    public boolean countGame(PlayerIdentifier playerId, LocalDate day, GameIdentifier gameId) {
        ActivityDayGameKey key = new ActivityDayGameKey(playerId.value(), day, gameId.value());
        if (countedGames.existsById(key)) {
            return false;
        }
        ActivityDayGameJpaEntity counted = new ActivityDayGameJpaEntity();
        counted.setPlayerId(playerId.value());
        counted.setActivityDate(day);
        counted.setGameId(gameId.value());
        countedGames.save(counted);

        ActivityDayJpaEntity entity = new ActivityDayJpaEntity();
        entity.setPlayerId(playerId.value());
        entity.setActivityDate(day);
        entity.setGamesCount(countedGames.countByPlayerIdAndActivityDate(playerId.value(), day));
        days.save(entity);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDay> findDays(PlayerIdentifier playerId, LocalDate from, LocalDate to) {
        return days.findByPlayerIdAndActivityDateBetweenOrderByActivityDateAsc(playerId.value(), from, to).stream()
                .map(entity -> new ActivityDay(entity.getActivityDate(), entity.getGamesCount()))
                .toList();
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        activities.deleteById(playerId.value());
        days.deleteByPlayerId(playerId.value());
        countedGames.deleteByPlayerId(playerId.value());
    }
}
