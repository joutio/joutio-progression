package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.application.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.BadgeCounters;
import com.joutio.progression.domain.model.DayStreak;
import com.joutio.progression.domain.model.EarnedBadges;
import com.joutio.progression.domain.model.TopicXpTally;
import com.joutio.progression.domain.model.WinStreak;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.query.BadgeProgress;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.BadgeProgressJson;
import com.joutio.progression.infrastructure.out.persistence.repository.BadgeProgressJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Read model des compteurs et badges, converti dans sa forme stockée. */
@Component
@SecondaryAdapter
public class BadgeProgressRepositoryAdapter implements BadgeProgressRepositoryPort {

    private final BadgeProgressJpaRepository badges;

    public BadgeProgressRepositoryAdapter(BadgeProgressJpaRepository badges) {
        this.badges = badges;
    }

    @Override
    @Transactional
    public void save(BadgeProgress progress) {
        BadgeProgressJpaEntity entity = new BadgeProgressJpaEntity();
        entity.setPlayerId(progress.playerId().value());
        entity.setProgress(toJson(progress));
        badges.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BadgeProgress> find(PlayerIdentifier playerId) {
        return badges.findById(playerId.value()).map(BadgeProgressRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        badges.deleteById(playerId.value());
    }

    private static BadgeProgressJson toJson(BadgeProgress progress) {
        BadgeCounters counters = progress.counters();
        Map<String, Integer> xpByTopic = new HashMap<>();
        counters.topicXp().xpByTopic().forEach((topicId, xp) -> xpByTopic.put(topicId.value(), xp.value()));
        DayStreak streak = counters.dayStreak();
        return new BadgeProgressJson(
                counters.humanDuels(),
                counters.humanWins(),
                counters.winStreak().current(),
                counters.winStreak().best(),
                counters.perfectDuels(),
                counters.fastAnswers().value(),
                counters.imageCorrectAnswers().value(),
                xpByTopic,
                streak.currentStreak(),
                streak.longestStreak(),
                streak.lastActiveDay(),
                counters.followersGained(),
                counters.challengesSent(),
                progress.badges().badges(),
                progress.version());
    }

    private static BadgeProgress toDomain(BadgeProgressJpaEntity entity) {
        BadgeProgressJson json = entity.getProgress();
        Map<TopicIdentifier, Xp> xpByTopic = new HashMap<>();
        json.xpByTopic().forEach((topicId, xp) -> xpByTopic.put(new TopicIdentifier(topicId), new Xp(xp)));
        BadgeCounters counters = new BadgeCounters(
                json.humanDuels(),
                json.humanWins(),
                new WinStreak(json.currentWinStreak(), json.bestWinStreak()),
                json.perfectDuels(),
                new AnswerCount(json.fastAnswers()),
                new AnswerCount(json.imageCorrectAnswers()),
                new TopicXpTally(xpByTopic),
                new DayStreak(json.currentDayStreak(), json.longestDayStreak(), json.lastActiveDay()),
                json.followersGained(),
                json.challengesSent());
        return new BadgeProgress(
                new PlayerIdentifier(entity.getPlayerId()),
                counters,
                new EarnedBadges(json.badges()),
                json.version());
    }
}
