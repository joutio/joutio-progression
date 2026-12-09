package com.joutio.progression.domain.model;

import org.jmolecules.ddd.types.ValueObject;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Les badges acquis par un joueur, dans l'ordre du catalogue. Un badge acquis ne se perd pas. */
public record EarnedBadges(Set<Badge> badges) implements ValueObject {

    public EarnedBadges {
        Set<Badge> ordered = EnumSet.noneOf(Badge.class);
        ordered.addAll(badges);
        badges = Collections.unmodifiableSet(ordered);
    }

    public static EarnedBadges none() {
        return new EarnedBadges(Set.of());
    }

    public boolean contains(Badge badge) {
        return badges.contains(badge);
    }

    public int count() {
        return badges.size();
    }

    public EarnedBadges with(Badge badge) {
        Set<Badge> updated = EnumSet.noneOf(Badge.class);
        updated.addAll(badges);
        updated.add(badge);
        return new EarnedBadges(updated);
    }
}
