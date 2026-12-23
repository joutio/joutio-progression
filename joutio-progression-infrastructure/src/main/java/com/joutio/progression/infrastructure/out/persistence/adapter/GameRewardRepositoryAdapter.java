package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.application.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.GameXp;
import com.joutio.progression.infrastructure.out.persistence.entity.GameRewardJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.entity.GameRewardKey;
import com.joutio.progression.infrastructure.out.persistence.repository.GameRewardJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Read model de la récompense d'une partie. */
@Component
@SecondaryAdapter
public class GameRewardRepositoryAdapter implements GameRewardRepositoryPort {

    private final GameRewardJpaRepository gameRewards;

    public GameRewardRepositoryAdapter(GameRewardJpaRepository gameRewards) {
        this.gameRewards = gameRewards;
    }

    @Override
    @Transactional
    public void save(GameReward reward) {
        GameRewardJpaEntity entity = new GameRewardJpaEntity();
        entity.setGameId(reward.gameId().value());
        entity.setPlayerId(reward.playerId().value());
        entity.setXp(reward.xp().value());
        entity.setVictoryBonus(reward.victoryBonus().value());
        entity.setRating(ratingValue(reward.rating()));
        entity.setRatingChange(reward.ratingChange().value());
        entity.setRated(reward.rated());
        entity.setBadges(reward.badges());
        entity.setMasteryTiers(reward.masteryTiers());
        entity.setStreakDay(reward.streakDay());
        entity.setVersion(reward.version());
        gameRewards.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GameReward> find(PlayerIdentifier playerId, GameIdentifier gameId) {
        return gameRewards.findById(new GameRewardKey(gameId.value(), playerId.value()))
                .map(GameRewardRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GameXp> findGameXp(PlayerIdentifier playerId, List<GameIdentifier> gameIds) {
        List<String> ids = gameIds.stream().map(GameIdentifier::value).toList();
        return gameRewards.findByPlayerIdAndGameIdIn(playerId.value(), ids).stream()
                .map(entity -> new GameXp(
                        new GameIdentifier(entity.getGameId()),
                        new Xp(entity.getXp()),
                        new EloChange(entity.getRatingChange()),
                        entity.isRated()))
                .toList();
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        gameRewards.deleteByPlayerId(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        gameRewards.deleteAllInBatch();
    }

    private static GameReward toDomain(GameRewardJpaEntity entity) {
        EloRating rating = null;
        if (entity.getRating() != null) {
            rating = new EloRating(entity.getRating());
        }
        return new GameReward(
                new GameIdentifier(entity.getGameId()),
                new PlayerIdentifier(entity.getPlayerId()),
                new Xp(entity.getXp()),
                new Xp(entity.getVictoryBonus()),
                rating,
                new EloChange(entity.getRatingChange()),
                entity.isRated(),
                entity.getBadges(),
                entity.getMasteryTiers(),
                entity.getStreakDay(),
                entity.getVersion());
    }

    private static @Nullable Integer ratingValue(@Nullable EloRating rating) {
        if (rating == null) {
            return null;
        }
        return rating.value();
    }
}
