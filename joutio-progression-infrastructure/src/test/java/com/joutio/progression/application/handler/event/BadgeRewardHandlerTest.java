package com.joutio.progression.application.handler.event;

import com.joutio.progression.domain.command.RewardProgressCommand.GrantRewardCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class BadgeRewardHandlerTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final CommandGateway commandGateway = mock(CommandGateway.class);
    private final BadgeRewardHandler handler = new BadgeRewardHandler(commandGateway);

    @Test
    void assiduityBronze_grantsTheMicahAvatar() {
        handler.on(new BadgeEarnedEvent("u1", Badge.ASSIDUITY_BRONZE, AT, "g1", null));

        verify(commandGateway).send(GrantRewardCommand.of("u1", RewardCode.MICAH_AVATAR, RewardSource.BADGE, AT));
    }

    @Test
    void otherBadges_grantNothing() {
        handler.on(new BadgeEarnedEvent("u1", Badge.FIRST_WIN, AT, "g1", null));

        verifyNoInteractions(commandGateway);
    }
}
