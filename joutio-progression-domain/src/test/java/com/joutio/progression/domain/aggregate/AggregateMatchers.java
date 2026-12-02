package com.joutio.progression.domain.aggregate;

import com.joutio.axon.test.JoutioAxonMatchers;
import org.axonframework.eventhandling.EventMessage;
import org.hamcrest.Matcher;

import java.util.List;
import java.util.function.Predicate;

/** Raccourcis de matchers sur les payloads d'événements. */
final class AggregateMatchers {

    private AggregateMatchers() {
    }

    @SuppressWarnings("unchecked")
    static <T> Matcher<? extends List<? super EventMessage<?>>> has(Class<T> type, Predicate<T> predicate) {
        return JoutioAxonMatchers.hasPayloadMatching(type, payload -> predicate.test((T) payload));
    }

    @SuppressWarnings("unchecked")
    static <T> Matcher<? extends List<? super EventMessage<?>>> only(Class<T> type, Predicate<T> predicate) {
        return JoutioAxonMatchers.singlePayloadMatching(type, payload -> predicate.test((T) payload));
    }
}
