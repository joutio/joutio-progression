package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import com.joutio.progression.domain.query.PlayerRewards;
import com.joutio.progression.domain.query.RewardGrant;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PlayerRewardsProjectionTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final PlayerRewardRepositoryPort rewards = mock(PlayerRewardRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final PlayerRewardsProjection projection = new PlayerRewardsProjection(rewards, emitter);

    @Test
    void aBadgeThatUnlocksAReward_grantsIt_andEmitsTheRewards() {
        when(rewards.find(PLAYER)).thenReturn(Optional.empty());

        projection.on(earned(Badge.ASSIDUITY_BRONZE), AT);

        PlayerRewards granted = new PlayerRewards(
                PLAYER,
                List.of(new RewardGrant(RewardCode.MICAH_AVATAR, Badge.ASSIDUITY_BRONZE, AT)),
                0);
        verify(rewards).save(granted);
        verify(emitter).emit(any(Class.class), any(java.util.function.Predicate.class), any(Object.class));
    }

    @Test
    void aRewardAlreadyUnlocked_isNotGrantedAgain() {
        PlayerRewards granted = new PlayerRewards(
                PLAYER,
                List.of(new RewardGrant(RewardCode.MICAH_AVATAR, Badge.ASSIDUITY_BRONZE, AT)),
                0);
        when(rewards.find(PLAYER)).thenReturn(Optional.of(granted));

        projection.on(earned(Badge.ASSIDUITY_BRONZE), AT);

        verify(rewards, never()).save(any());
        verifyNoInteractions(emitter);
    }

    @Test
    void aBadgeWithoutReward_changesNothing() {
        when(rewards.find(PLAYER)).thenReturn(Optional.empty());

        projection.on(earned(Badge.FIRST_WIN), AT);

        verify(rewards, never()).save(any());
        verifyNoInteractions(emitter);
    }

    private static BadgeProgressEvent.BadgeEarnedEvent earned(Badge badge) {
        return new BadgeProgressEvent.BadgeEarnedEvent(PLAYER, badge, null, AT);
    }
}
