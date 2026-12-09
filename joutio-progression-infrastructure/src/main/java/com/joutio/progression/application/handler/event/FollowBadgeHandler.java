package com.joutio.progression.application.handler.event;

import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/** Badge Social : un abonné gagné (player) compte pour le joueur suivi, une fois par suiveur. */
@Component
@ProcessingGroup("follow-badge")
public class FollowBadgeHandler {

    private final CommandGateway commandGateway;

    public FollowBadgeHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        if (JoutioConstants.SYSTEM_USER_ID.equals(event.followedId().value())) {
            return;
        }
        commandGateway.send(BadgeProgressCommand.CountFollowerCommand.of(
                new PlayerIdentifier(event.followedId().value()),
                new PlayerIdentifier(event.followerId().value()),
                event.followedAt()));
    }
}
