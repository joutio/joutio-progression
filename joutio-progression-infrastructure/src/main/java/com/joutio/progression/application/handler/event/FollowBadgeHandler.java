package com.joutio.progression.application.handler.event;

import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.event.PlayerFollowEvent.PlayerFollowedEvent;
import com.joutio.progression.domain.command.BadgeProgressCommand.RecordBadgeCounterCommand;
import com.joutio.progression.domain.model.BadgeMetric;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/** Badge Social : un abonné gagné (player) compte pour le joueur suivi, une fois par suiveur. Un désabonnement ne retire rien. */
@Component
@ProcessingGroup("follow-badge")
public class FollowBadgeHandler {

    private final CommandGateway commandGateway;

    public FollowBadgeHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(PlayerFollowedEvent event) {
        if (!JoutioConstants.SYSTEM_USER_ID.equals(event.followedId())) {
            commandGateway.send(RecordBadgeCounterCommand.of(event.followedId(), BadgeMetric.FOLLOWERS_GAINED,
                    event.followerId()));
        }
    }
}
