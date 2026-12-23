package com.joutio.progression.application.handler.event;

import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.AccountDeletionIdentifier;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.progression.application.port.out.ActivityRepositoryPort;
import com.joutio.progression.application.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.application.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.application.port.out.GameRewardRepositoryPort;
import com.joutio.progression.application.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.application.port.out.TopicProgressRepositoryPort;
import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Xp;
import com.joutio.progression.domain.query.TopicProgress;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountDeletionHandlerTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final TopicProgressRepositoryPort topics = mock(TopicProgressRepositoryPort.class);
    private final DuelProgressRepositoryPort duels = mock(DuelProgressRepositoryPort.class);
    private final BadgeProgressRepositoryPort badges = mock(BadgeProgressRepositoryPort.class);
    private final GameRewardRepositoryPort gameRewards = mock(GameRewardRepositoryPort.class);
    private final PlayerRewardRepositoryPort rewards = mock(PlayerRewardRepositoryPort.class);
    private final UnlockRepositoryPort unlocks = mock(UnlockRepositoryPort.class);
    private final ActivityRepositoryPort activities = mock(ActivityRepositoryPort.class);
    private final AxonEventStoreErasureService eventStore = mock(AxonEventStoreErasureService.class);

    @Test
    void erasesEveryReadModel_andTheAggregatesOfThePlayer() {
        when(topics.findAll(PLAYER))
                .thenReturn(List.of(new TopicProgress(PLAYER, new TopicIdentifier("t1"), new Xp(150), 1, 0)));
        AccountDeletionHandler handler = new AccountDeletionHandler(
                topics, duels, badges, gameRewards, rewards, unlocks, activities, eventStore);

        handler.on(new UserEvent.UserAccountDeletedEvent(
                new UserIdentifier("u1"), new AccountDeletionIdentifier("d1"), AT));

        verify(topics).delete(PLAYER);
        verify(duels).delete(PLAYER);
        verify(badges).delete(PLAYER);
        verify(gameRewards).delete(PLAYER);
        verify(rewards).delete(PLAYER);
        verify(unlocks).delete(PLAYER);
        verify(activities).delete(PLAYER);
        verify(eventStore).eraseAggregates(List.of("duel-progress:u1", "badge-progress:u1", "topic-progress:u1:t1"));
    }
}
