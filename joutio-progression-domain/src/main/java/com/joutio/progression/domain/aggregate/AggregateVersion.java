package com.joutio.progression.domain.aggregate;

import org.axonframework.modelling.command.AggregateLifecycle;

/**
 * Version des records portés par les événements : la séquence de l'événement dans son agrégat, tirée de
 * {@link AggregateLifecycle#getVersion()}.
 */
final class AggregateVersion {

    private AggregateVersion() {
    }

    /** Séquence du prochain événement appliqué par la commande en cours. */
    static long next() {
        Long current = AggregateLifecycle.getVersion();
        return current == null ? 0 : current + 1;
    }
}
