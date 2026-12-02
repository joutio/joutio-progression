package com.joutio.progression.domain.model;

/**
 * Progression d'un joueur dans un sujet : XP cumulée et parties humaines jouées. L'état de
 * {@code TopicProgressAggregate} ; un entraînement contre le bot ne rapporte aucune XP et ne compte pas comme partie.
 */
public record TopicProgress(
        String topicId,
        int xp,
        int games
) {
    public static TopicProgress of(String topicId, int xp, int games) {
        return new TopicProgress(topicId, xp, games);
    }

    /** Palier de maîtrise atteint dans ce sujet. */
    public MasteryTier tier() {
        return MasteryTier.tierFor(xp);
    }
}
