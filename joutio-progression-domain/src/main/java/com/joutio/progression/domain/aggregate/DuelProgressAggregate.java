package com.joutio.progression.domain.aggregate;

import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.EloRules;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * La progression d'un joueur en duel contre des humains ({@code duel-progress:<userId>}) : Elo, meilleur Elo, duels
 * classés, bilan et séries. Chaque partie est comptée une fois. Plafond anti-farm : au-delà de
 * {@link EloRules#DAILY_OPPONENT_CAP} duels contre le même adversaire le même jour, le duel compte au bilan sans faire
 * évoluer l'Elo. Chaque événement porte la progression entière, à la version de sa séquence.
 */
@Aggregate
public class DuelProgressAggregate {

    @AggregateIdentifier
    private String duelProgressId;
    private DuelProgress progress;
    private final Set<String> recordedGameIds = new HashSet<>();
    /** Duels classés par adversaire et par jour ({@code jour|adversaire}). */
    private final Map<String, Integer> ratedByOpponentDay = new HashMap<>();

    protected DuelProgressAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(DuelProgressCommand.RecordDuelCommand command) {
        if (recordedGameIds.contains(command.gameId())) {
            return;
        }
        DuelProgress before = progress == null ? DuelProgress.initial(command.userId()) : progress;
        boolean rated = ratedByOpponentDay.getOrDefault(opponentDay(command.day().toString(), command.opponentId()), 0)
                < EloRules.DAILY_OPPONENT_CAP;
        int rating = rated
                ? EloRules.newRating(before.rating(), command.opponentRating(), command.outcome().eloScore())
                : before.rating();
        DuelProgress after = before.after(command.outcome(), command.gameScore(), rating, rated)
                .at(command.userId(), AggregateVersion.next());
        AggregateLifecycle.apply(new DuelProgressEvent.DuelProgressChangedEvent(command.userId(), command.gameId(),
                command.opponentId(), command.day(), after, rating - before.rating(), rated, Instant.now()));
    }

    @EventSourcingHandler
    void on(DuelProgressEvent.DuelProgressChangedEvent event) {
        this.duelProgressId = DuelProgressCommand.duelProgressId(event.userId());
        this.progress = event.progress();
        this.recordedGameIds.add(event.gameId());
        if (event.rated()) {
            ratedByOpponentDay.merge(opponentDay(event.day().toString(), event.opponentId()), 1, Integer::sum);
        }
    }

    private static String opponentDay(String day, String opponentId) {
        return day + "|" + opponentId;
    }
}
