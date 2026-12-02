package com.joutio.progression.application.service;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.GameReward;
import com.joutio.progression.domain.model.GameRewardResponse;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.port.out.GameRewardVersionPort;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Récompense d'un duel en ressource ({@link GetGameRewardQuery}) : lecture pour un joueur, et émission à chaque
 * écriture qui la change. {@link #changed(String)} s'appelle dans le handler qui vient d'écrire : version incrémentée
 * dans la même transaction ({@code game_reward_version}), émission au commit, à chaque joueur récompensé de la partie
 * seulement.
 */
@Service
public class GameRewardService {

    private final GameRewardRepositoryPort gameRewards;
    private final DuelProgressRepositoryPort duels;
    private final UnlockRepositoryPort unlocks;
    private final GameRewardVersionPort versions;
    private final QueryUpdateEmitter emitter;

    public GameRewardService(GameRewardRepositoryPort gameRewards, DuelProgressRepositoryPort duels,
                             UnlockRepositoryPort unlocks, GameRewardVersionPort versions, QueryUpdateEmitter emitter) {
        this.gameRewards = gameRewards;
        this.duels = duels;
        this.unlocks = unlocks;
        this.versions = versions;
        this.emitter = emitter;
    }

    /** La récompense de la partie vue par ce joueur, vide s'il n'a pas (encore) été récompensé pour elle. */
    public Optional<GameRewardResponse> read(String gameId, String userId) {
        return read(gameId, userId, gameRewards.findByGame(gameId), versions.current(gameId));
    }

    public void changed(String gameId) {
        long version = versions.increment(gameId);
        List<GameReward> rows = gameRewards.findByGame(gameId);
        for (GameReward row : rows) {
            read(gameId, row.userId(), rows, version).ifPresent(reward -> emitter.emit(GetGameRewardQuery.class,
                    query -> query.key().equals(GetGameRewardQuery.key(row.userId(), gameId)), reward));
        }
    }

    private Optional<GameRewardResponse> read(String gameId, String userId, List<GameReward> rows, long version) {
        GameReward player = rows.stream().filter(row -> row.userId().equals(userId)).findFirst().orElse(null);
        if (player == null || player.topicId() == null) {
            return Optional.empty();
        }
        GameReward opponent = rows.stream().filter(row -> !row.userId().equals(userId)).findFirst().orElse(null);
        DuelProgress duel = duels.findAll(List.of(userId)).getOrDefault(userId, DuelProgress.initial());
        List<Badge> badges = unlocks.findByUserId(userId).badges().stream()
                .filter(unlock -> gameId.equals(unlock.gameId()))
                .sorted(Comparator.comparing(BadgeUnlock::earnedAt).thenComparing(BadgeUnlock::badge))
                .map(BadgeUnlock::badge)
                .toList();
        return Optional.of(GameRewardResponse.of(player, opponent, duel, badges, version));
    }
}
