package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.PlayerTitle;
import com.joutio.progression.domain.model.TopicXpTally;
import com.joutio.progression.domain.model.Xp;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Titres thématiques débloqués par un joueur ({@code GetTitlesQuery}). Chaque palier atteint est exposé : un joueur
 * peut porter un palier dépassé. Le sujet n'est donné que par son id : le client compose le nom et le titre porté.
 */
@QueryModel
public record PlayerTitles(List<Title> titles) {

    /**
     * @param key                 clé du titre, telle qu'attendue par {@code PUT /api/profiles/{id}/title}
     * @param tierProgressPercent progression (0–100) vers le palier suivant du sujet
     * @param tierRemainingXp     XP restante avant le palier suivant (0 au dernier palier)
     * @param nextTier            palier suivant, {@code null} au dernier
     */
    public record Title(
            String key,
            TopicIdentifier topicId,
            MasteryTier tier,
            int tierProgressPercent,
            Xp tierRemainingXp,
            @Nullable MasteryTier nextTier,
            Instant unlockedAt
    ) {
    }

    /** Plus récents d'abord, puis palier le plus haut. */
    public static PlayerTitles of(List<TitleUnlock> unlocks, TopicXpTally topicXp) {
        List<Title> titles = unlocks.stream()
                .sorted(Comparator.comparing(TitleUnlock::unlockedAt, Comparator.reverseOrder())
                        .thenComparing(TitleUnlock::tier, Comparator.reverseOrder()))
                .map(unlock -> title(unlock, topicXp.of(unlock.topicId())))
                .toList();
        return new PlayerTitles(titles);
    }

    private static Title title(TitleUnlock unlock, Xp xp) {
        MasteryTier tier = unlock.tier();
        return new Title(
                new PlayerTitle(unlock.topicId(), tier).key(),
                unlock.topicId(),
                tier,
                tier.progressPercent(xp),
                tier.remainingXp(xp),
                tier.next(),
                unlock.unlockedAt());
    }
}
