package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Les badges d'un joueur. Chaque événement porte les compteurs et badges entiers après lui ({@code progress}, à sa
 * version) : le client l'applique tel quel à la ressource {@code badge-progress}.
 */
public sealed interface BadgeProgressEvent {

    String userId();

    /** L'état après l'événement. */
    BadgeProgress progress();

    /**
     * Un fait compté : les compteurs et les badges entiers après lui. {@code sourceKey} identifie le fait
     * ({@code game:<gameId>} ou {@code <METRIC>:<sourceId>}), une seule fois.
     */
    record BadgeProgressChangedEvent(String userId, String sourceKey, BadgeProgress progress, Instant changedAt)
            implements BadgeProgressEvent {
    }

    /**
     * Un badge acquis ; {@code gameId} est la partie qui l'a débloqué, {@code null} hors duel. Suit le
     * {@link BadgeProgressChangedEvent} du même fait, avec le même état à sa propre version.
     */
    record BadgeEarnedEvent(String userId, Badge badge, Instant earnedAt, @Nullable String gameId,
                            BadgeProgress progress) implements BadgeProgressEvent {
    }
}
