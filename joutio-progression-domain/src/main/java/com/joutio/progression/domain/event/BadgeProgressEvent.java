package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/** Les badges d'un joueur. */
public interface BadgeProgressEvent {

    String userId();

    /**
     * Un fait compté : les compteurs et les badges entiers après lui. {@code sourceKey} identifie le fait
     * ({@code game:<gameId>} ou {@code <METRIC>:<sourceId>}), une seule fois.
     */
    record BadgeProgressChangedEvent(String userId, String sourceKey, BadgeProgress progress, Instant changedAt)
            implements BadgeProgressEvent {
    }

    /** Un badge acquis ; {@code gameId} est la partie qui l'a débloqué, {@code null} hors duel. */
    record BadgeEarnedEvent(String userId, Badge badge, Instant earnedAt, @Nullable String gameId)
            implements BadgeProgressEvent {
    }
}
