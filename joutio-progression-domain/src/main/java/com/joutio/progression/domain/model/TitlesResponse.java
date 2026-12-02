package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Titres thématiques débloqués par un joueur ({@link com.joutio.progression.domain.query.ProgressionQuery.GetTitlesQuery}),
 * datés par le read model des déblocages. Chaque palier atteint est exposé : un joueur peut porter un palier dépassé.
 * Le titre porté est un champ du profil (ressource {@code profile} de joutio-player) ; le sujet n'est donné que par son
 * id : le client compose le nom et le titre porté.
 */
public record TitlesResponse(List<TitleResponse> titles) {

    /**
     * Un titre débloqué.
     *
     * @param key                 clé du titre, telle qu'attendue par {@code PUT /api/profiles/{id}/title}
     * @param tierProgressPercent progression (0–100) vers le palier suivant du sujet
     * @param tierRemainingXp     XP restante avant le palier suivant (0 au dernier palier)
     * @param nextTier            palier suivant, {@code null} au dernier
     */
    public record TitleResponse(
            String key,
            String topicId,
            String tier,
            int tierProgressPercent,
            int tierRemainingXp,
            @Nullable String nextTier,
            Instant unlockedAt
    ) {
    }

    /** Plus récents d'abord, puis palier le plus haut. */
    public static TitlesResponse of(List<TitleUnlock> unlocks, java.util.Map<String, Integer> xpByTopic) {
        List<TitleResponse> titles = unlocks.stream()
                .sorted(Comparator.comparing(TitleUnlock::unlockedAt, Comparator.reverseOrder())
                        .thenComparing(TitleUnlock::tier, Comparator.reverseOrder()))
                .map(unlock -> {
                    MasteryTier tier = unlock.tier();
                    int xp = xpByTopic.getOrDefault(unlock.topicId(), 0);
                    return new TitleResponse(new PlayerTitle(unlock.topicId(), tier).key(), unlock.topicId(),
                            tier.name(), tier.progressPercent(xp), tier.remainingXp(xp),
                            tier.next() == null ? null : tier.next().name(), unlock.unlockedAt());
                })
                .toList();
        return new TitlesResponse(titles);
    }
}
