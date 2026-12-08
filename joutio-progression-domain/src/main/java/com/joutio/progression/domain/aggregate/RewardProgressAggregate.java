package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.RewardProgressCommand;
import com.joutio.progression.domain.event.RewardProgressEvent;
import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardGrant;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Les récompenses définitives d'un joueur ({@code reward-progress:<userId>}) : une récompense accordée l'est une fois,
 * et n'est jamais retirée. Chaque événement porte les récompenses entières, à la version de sa séquence.
 */
@Aggregate
public class RewardProgressAggregate {

    @AggregateIdentifier
    private String rewardProgressId;
    private PlayerRewards rewards;

    protected RewardProgressAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(RewardProgressCommand.GrantRewardCommand command) {
        PlayerRewards current = rewards == null ? PlayerRewards.empty(command.userId()) : rewards;
        if (current.has(command.rewardCode())) {
            return;
        }
        RewardGrant grant = new RewardGrant(command.rewardCode(), command.source(), command.unlockedAt());
        AggregateLifecycle.apply(new RewardProgressEvent.RewardGrantedEvent(command.userId(), command.rewardCode(),
                command.source(), command.unlockedAt(), current.with(grant, AggregateVersion.next())));
    }

    @EventSourcingHandler
    void on(RewardProgressEvent.RewardGrantedEvent event) {
        this.rewardProgressId = RewardProgressCommand.rewardProgressId(event.userId());
        this.rewards = event.rewards();
    }
}
