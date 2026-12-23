package com.joutio.progression.application.handler.event;

import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent;
import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.application.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.application.port.out.GameRewardRepositoryPort;
import com.joutio.progression.application.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.application.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.identifier.BadgeProgressIdentifier;
import com.joutio.progression.domain.identifier.DuelProgressIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicProgressIdentifier;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Suppression du compte : read models du joueur effacés, puis ses agrégats de progression dans l'event store. */
@Component
@ProcessingGroup("account-deletion-progression")
public class AccountDeletionHandler {

    private final TopicProgressRepositoryPort topics;
    private final DuelProgressRepositoryPort duels;
    private final BadgeProgressRepositoryPort badges;
    private final GameRewardRepositoryPort gameRewards;
    private final PlayerRewardRepositoryPort rewards;
    private final UnlockRepositoryPort unlocks;
    private final ActivityRepositoryPort activities;
    private final AxonEventStoreErasureService eventStore;

    public AccountDeletionHandler(TopicProgressRepositoryPort topics,
                                  DuelProgressRepositoryPort duels,
                                  BadgeProgressRepositoryPort badges,
                                  GameRewardRepositoryPort gameRewards,
                                  PlayerRewardRepositoryPort rewards,
                                  UnlockRepositoryPort unlocks,
                                  ActivityRepositoryPort activities,
                                  AxonEventStoreErasureService eventStore) {
        this.topics = topics;
        this.duels = duels;
        this.badges = badges;
        this.gameRewards = gameRewards;
        this.rewards = rewards;
        this.unlocks = unlocks;
        this.activities = activities;
        this.eventStore = eventStore;
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserAccountDeletedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(event.userId().value());
        List<String> aggregateIds = new ArrayList<>();
        aggregateIds.add(DuelProgressIdentifier.of(playerId).value());
        aggregateIds.add(BadgeProgressIdentifier.of(playerId).value());
        topics.findAll(playerId).forEach(progress ->
                aggregateIds.add(TopicProgressIdentifier.of(playerId, progress.topicId()).value()));

        topics.delete(playerId);
        duels.delete(playerId);
        badges.delete(playerId);
        gameRewards.delete(playerId);
        rewards.delete(playerId);
        unlocks.delete(playerId);
        activities.delete(playerId);
        eventStore.eraseAggregates(aggregateIds);
    }
}
