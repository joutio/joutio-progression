package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.application.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.RewardGrant;
import com.joutio.progression.infrastructure.out.persistence.entity.PlayerRewardJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.repository.PlayerRewardJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Une ligne par récompense : la version des récompenses est la plus haute. */
@Component
@SecondaryAdapter
public class PlayerRewardRepositoryAdapter implements PlayerRewardRepositoryPort {

    private final PlayerRewardJpaRepository rewards;

    public PlayerRewardRepositoryAdapter(PlayerRewardJpaRepository rewards) {
        this.rewards = rewards;
    }

    @Override
    @Transactional
    public void save(PlayerRewards playerRewards) {
        for (RewardGrant grant : playerRewards.rewards()) {
            PlayerRewardJpaEntity entity = new PlayerRewardJpaEntity();
            entity.setPlayerId(playerRewards.playerId().value());
            entity.setRewardCode(grant.code());
            entity.setBadge(grant.badge());
            entity.setUnlockedAt(grant.unlockedAt());
            entity.setVersion(playerRewards.version());
            rewards.save(entity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerRewards> find(PlayerIdentifier playerId) {
        List<PlayerRewardJpaEntity> rows = rewards.findByPlayerId(playerId.value());
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        List<RewardGrant> grants = rows.stream()
                .map(row -> new RewardGrant(row.getRewardCode(), row.getBadge(), row.getUnlockedAt()))
                .toList();
        long version = rows.stream().mapToLong(PlayerRewardJpaEntity::getVersion).max().orElse(-1);
        return Optional.of(new PlayerRewards(playerId, grants, version));
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        rewards.deleteByPlayerId(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        rewards.deleteAllInBatch();
    }
}
