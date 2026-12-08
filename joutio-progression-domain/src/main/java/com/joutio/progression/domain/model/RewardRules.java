package com.joutio.progression.domain.model;

import java.util.Optional;

/**
 * Déclencheurs des récompenses. Le badge reste une réussite autonome : c'est cette règle qui décide, côté
 * récompenses, qu'un badge débloque un droit. Le catalogue affiché (récompense, badge, cible) est tenu par le client
 * ({@code @joutio/client}), à garder aligné.
 */
public final class RewardRules {

    private RewardRules() {
    }

    /** Récompense débloquée par un badge, si elle existe. */
    public static Optional<RewardCode> forBadge(Badge badge) {
        if (badge == Badge.ASSIDUITY_BRONZE) {
            return Optional.of(RewardCode.MICAH_AVATAR);
        }
        return Optional.empty();
    }
}
