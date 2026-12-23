package com.joutio.progression.infrastructure.out.persistence.adapter;

import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import com.joutio.progression.domain.model.WinStreak;
import com.joutio.progression.domain.query.DuelProgress;
import com.joutio.progression.infrastructure.out.persistence.entity.DuelProgressJpaEntity;
import com.joutio.progression.infrastructure.out.persistence.repository.DuelProgressJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Read model de la progression en duel. */
@Component
@SecondaryAdapter
public class DuelProgressRepositoryAdapter implements DuelProgressRepositoryPort {

    private final DuelProgressJpaRepository duels;

    public DuelProgressRepositoryAdapter(DuelProgressJpaRepository duels) {
        this.duels = duels;
    }

    @Override
    @Transactional
    public void save(DuelProgress progress) {
        DuelProgressJpaEntity entity = new DuelProgressJpaEntity();
        entity.setPlayerId(progress.playerId().value());
        entity.setRating(progress.rating().value());
        entity.setPeakRating(progress.peakRating().value());
        entity.setRatedGames(progress.ratedGames());
        entity.setWins(progress.wins());
        entity.setDraws(progress.draws());
        entity.setLosses(progress.losses());
        entity.setCurrentWinStreak(progress.winStreak().current());
        entity.setBestWinStreak(progress.winStreak().best());
        entity.setBestScore(progress.bestScore().value());
        entity.setVersion(progress.version());
        duels.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DuelProgress> find(PlayerIdentifier playerId) {
        return duels.findById(playerId.value()).map(DuelProgressRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<PlayerIdentifier, DuelProgress> findAll(List<PlayerIdentifier> playerIds) {
        List<String> ids = playerIds.stream().map(PlayerIdentifier::value).toList();
        return duels.findAllById(ids).stream()
                .map(DuelProgressRepositoryAdapter::toDomain)
                .collect(Collectors.toMap(DuelProgress::playerId, progress -> progress));
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        duels.deleteById(playerId.value());
    }

    private static DuelProgress toDomain(DuelProgressJpaEntity entity) {
        return new DuelProgress(
                new PlayerIdentifier(entity.getPlayerId()),
                new EloRating(entity.getRating()),
                new EloRating(entity.getPeakRating()),
                entity.getRatedGames(),
                entity.getWins(),
                entity.getDraws(),
                entity.getLosses(),
                new WinStreak(entity.getCurrentWinStreak(), entity.getBestWinStreak()),
                new GameScore(entity.getBestScore()),
                entity.getVersion());
    }
}
