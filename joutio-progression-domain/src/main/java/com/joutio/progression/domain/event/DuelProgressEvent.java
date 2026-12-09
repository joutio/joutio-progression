package com.joutio.progression.domain.event;

import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.GameScore;
import org.jmolecules.event.types.DomainEvent;
import java.time.Instant;
import java.time.LocalDate;

/** La progression d'un joueur en duel contre des humains. */
public sealed interface DuelProgressEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /**
     * Un duel entre humains compté : son issue et son score, l'Elo du joueur avant lui et sa variation. Au-delà du
     * plafond anti-farm, le duel n'est pas classé ({@code rated} faux) et la variation est nulle.
     */
    record DuelRecordedEvent(
            PlayerIdentifier playerId,
            GameIdentifier gameId,
            PlayerIdentifier opponentId,
            DuelOutcome outcome,
            GameScore score,
            EloRating ratingBefore,
            EloChange ratingChange,
            boolean rated,
            LocalDate day,
            Instant recordedAt
    ) implements DuelProgressEvent {

        public EloRating ratingAfter() {
            return ratingBefore.plus(ratingChange);
        }
    }
}
