package com.joutio.progression.application.aggregate;

import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.identifier.DuelProgressIdentifier;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.model.CountedOnce;
import com.joutio.progression.domain.model.DailyRatedDuels;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.EloRules;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

/**
 * La progression d'un joueur en duel contre des humains : chaque partie compte une fois. Au-delà de
 * {@link EloRules#DAILY_OPPONENT_CAP} duels classés contre le même adversaire le même jour, le duel compte au bilan sans
 * faire évoluer l'Elo.
 */
@Aggregate
public class DuelProgressAggregate implements AggregateRoot<DuelProgressAggregate, DuelProgressIdentifier> {

    @AggregateIdentifier
    private DuelProgressIdentifier duelProgressId;
    private EloRating rating = EloRating.initial();
    private DailyRatedDuels ratedDuels = DailyRatedDuels.none();
    private CountedOnce<GameIdentifier> recordedGames = CountedOnce.none();

    protected DuelProgressAggregate() {
    }

    @Override
    public DuelProgressIdentifier getId() {
        return duelProgressId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(DuelProgressCommand.RecordDuelCommand command) {
        if (recordedGames.contains(command.gameId())) {
            return;
        }
        DuelPerformance performance = command.performance();
        boolean rated = !ratedDuels.capReached(command.opponentId(), command.day());
        EloChange change = EloChange.none();
        if (rated) {
            change = rating.changeAgainst(command.opponentRating(), performance.outcome());
        }
        AggregateLifecycle.apply(new DuelProgressEvent.DuelRecordedEvent(
                command.playerId(),
                command.gameId(),
                command.opponentId(),
                performance.outcome(),
                performance.score(),
                rating,
                change,
                rated,
                command.day(),
                command.endedAt()));
    }

    @EventSourcingHandler
    void on(DuelProgressEvent.DuelRecordedEvent event) {
        this.duelProgressId = DuelProgressIdentifier.of(event.playerId());
        this.rating = event.ratingAfter();
        this.recordedGames = recordedGames.with(event.gameId());
        if (event.rated()) {
            this.ratedDuels = ratedDuels.with(event.opponentId(), event.day());
        }
    }
}
