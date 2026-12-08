package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardGrant;

import com.joutio.progression.domain.command.RewardProgressCommand.GrantRewardCommand;
import com.joutio.progression.domain.event.RewardProgressEvent.RewardGrantedEvent;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.joutio.progression.domain.aggregate.AggregateMatchers.only;

class RewardProgressAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final AggregateTestFixture<RewardProgressAggregate> fixture =
            new AggregateTestFixture<>(RewardProgressAggregate.class);

    @Test
    void reward_isGrantedOnce_withTheWholeRewards() {
        fixture.givenNoPriorActivity()
                .when(GrantRewardCommand.of("u1", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT))
                .expectEventsMatching(only(RewardGrantedEvent.class,
                        event -> event.rewardCode() == RewardCode.MICAH_AVATAR
                                && event.rewards().has(RewardCode.MICAH_AVATAR)
                                && "u1".equals(event.rewards().userId()) && event.rewards().version() == 0));
        fixture.given(new RewardGrantedEvent("u1", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT,
                        PlayerRewards.empty("u1").with(new RewardGrant(RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT), 0)))
                .when(GrantRewardCommand.of("u1", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT))
                .expectNoEvents();
    }
}
