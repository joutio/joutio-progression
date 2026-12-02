package com.joutio.progression.application.service;

import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.ProgressionResponse;
import com.joutio.progression.domain.model.RewardsResponse;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.port.out.LiveVersionPort;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetPlayerProgressionQuery;
import com.joutio.progression.domain.query.RewardQuery.GetRewardsQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Les ressources calculées d'un joueur : progression publique (progression en duel et badges) et récompenses. Elles
 * mêlent plusieurs read models : version = compteur {@code live_version}, incrémenté par le handler qui écrit (même
 * transaction), puis valeur entière émise au commit.
 */
@Service
public class PlayerLiveViews {

    static final String PROGRESSION = "progression";
    static final String REWARDS = "rewards";

    private final DuelProgressRepositoryPort duels;
    private final BadgeProgressRepositoryPort badges;
    private final PlayerRewardRepositoryPort rewards;
    private final LiveVersionPort versions;
    private final QueryUpdateEmitter emitter;

    public PlayerLiveViews(DuelProgressRepositoryPort duels, BadgeProgressRepositoryPort badges,
                           PlayerRewardRepositoryPort rewards, LiveVersionPort versions, QueryUpdateEmitter emitter) {
        this.duels = duels;
        this.badges = badges;
        this.rewards = rewards;
        this.versions = versions;
        this.emitter = emitter;
    }

    /** Progressions publiques, une par identifiant (neutre pour un joueur sans duel). */
    public List<ProgressionResponse> progressions(List<String> userIds) {
        Map<String, DuelProgress> duelById = duels.findAll(userIds);
        Map<String, BadgeProgress> badgesById = badges.findAll(userIds);
        return userIds.stream()
                .map(userId -> ProgressionResponse.of(userId,
                        duelById.getOrDefault(userId, DuelProgress.initial()),
                        badgesById.containsKey(userId) ? badgesById.get(userId).badges() : Set.of(),
                        versions.current(PROGRESSION, userId)))
                .toList();
    }

    public ProgressionResponse progression(String userId) {
        return progressions(List.of(userId)).getFirst();
    }

    public void progressionChanged(String userId) {
        long version = versions.increment(PROGRESSION, userId);
        ProgressionResponse progression = progression(userId);
        emitter.emit(GetPlayerProgressionQuery.class, query -> query.userId().equals(userId), progression);
    }

    public PlayerRewards rewards(String userId) {
        return new PlayerRewards(userId, rewards.findRewards(userId));
    }

    public RewardsResponse rewardsResource(String userId) {
        return RewardsResponse.of(rewards(userId), versions.current(REWARDS, userId));
    }

    public void rewardsChanged(String userId) {
        long version = versions.increment(REWARDS, userId);
        PlayerRewards current = rewards(userId);
        emitter.emit(GetRewardsQuery.class, query -> query.userId().equals(userId), RewardsResponse.of(current, version));
    }
}
