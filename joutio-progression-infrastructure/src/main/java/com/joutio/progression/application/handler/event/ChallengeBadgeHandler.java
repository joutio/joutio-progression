package com.joutio.progression.application.handler.event;

import com.joutio.matchmaking.domain.event.RoomEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.RoomIdentifier;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Badge Défis : un défi ou une revanche compte pour son initiateur seulement s'il a produit une partie
 * ({@code RoomCompletedEvent} de matchmaking), une fois par salle.
 */
@Component
@ProcessingGroup("challenge-badge")
public class ChallengeBadgeHandler {

    private final CommandGateway commandGateway;

    public ChallengeBadgeHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(RoomEvent.RoomCompletedEvent event) {
        boolean challenge = event.origin().requiresAcceptance();
        if (!challenge || JoutioConstants.SYSTEM_USER_ID.equals(event.initiatorId().value())) {
            return;
        }
        commandGateway.send(BadgeProgressCommand.CountChallengeCommand.of(
                new PlayerIdentifier(event.initiatorId().value()),
                new RoomIdentifier(event.roomId().value()),
                event.completedAt()));
    }
}
