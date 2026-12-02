package com.joutio.progression.application.handler.event;

import com.joutio.matchmaking.domain.event.RoomEvent.RoomCompletedEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.progression.domain.command.BadgeProgressCommand.RecordBadgeCounterCommand;
import com.joutio.progression.domain.model.BadgeMetric;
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
    public void on(RoomCompletedEvent event) {
        if (event.origin() != null && event.origin().requiresAcceptance() && event.initiatorId() != null
                && !JoutioConstants.SYSTEM_USER_ID.equals(event.initiatorId())) {
            commandGateway.send(RecordBadgeCounterCommand.of(event.initiatorId(), BadgeMetric.CHALLENGES_SENT,
                    event.roomId()));
        }
    }
}
