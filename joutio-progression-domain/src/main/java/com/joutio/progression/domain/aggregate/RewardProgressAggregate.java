package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.RewardProgressCommand;
import com.joutio.progression.domain.event.RewardProgressEvent;
import com.joutio.progression.domain.model.RewardCode;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.EnumSet;
import java.util.Set;

/**
 * Les récompenses définitives d'un joueur ({@code reward-progress:<userId>}) : une récompense accordée l'est une fois,
 * et n'est jamais retirée.
 */
@Aggregate
public class RewardProgressAggregate {

    @AggregateIdentifier
    private String rewardProgressId;
    private final Set<RewardCode> rewards = EnumSet.noneOf(RewardCode.class);

    protected RewardProgressAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(RewardProgressCommand.GrantRewardCommand command) {
        if (!rewards.contains(command.rewardCode())) {
            AggregateLifecycle.apply(new RewardProgressEvent.RewardGrantedEvent(command.userId(), command.rewardCode(),
                    command.source(), command.unlockedAt()));
        }
    }

    @EventSourcingHandler
    void on(RewardProgressEvent.RewardGrantedEvent event) {
        this.rewardProgressId = RewardProgressCommand.rewardProgressId(event.userId());
        this.rewards.add(event.rewardCode());
    }
}
