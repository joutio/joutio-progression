package com.joutio.progression.application.handler.event;

import com.joutio.progression.domain.command.RewardProgressCommand.GrantRewardCommand;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.model.RewardRules;
import com.joutio.progression.domain.model.RewardSource;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/** Un badge qui débloque une récompense ({@link RewardRules}) l'accorde, de façon idempotente. */
@Component
@ProcessingGroup("reward-grant")
public class BadgeRewardHandler {

    private final CommandGateway commandGateway;

    public BadgeRewardHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(BadgeEarnedEvent event) {
        RewardRules.forBadge(event.badge()).ifPresent(rewardCode -> commandGateway.send(
                GrantRewardCommand.of(event.userId(), rewardCode, RewardSource.BADGE, event.earnedAt())));
    }
}
