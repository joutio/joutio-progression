package com.joutio.progression.domain.query;

import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.EloChange;
import com.joutio.progression.domain.model.EloRating;
import com.joutio.progression.domain.model.Xp;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Ce qu'un duel entre humains a rapporté à un joueur ({@code GetGameRewardQuery}), assemblé par la projection depuis
 * les faits de ses progressions, dans l'ordre où ils arrivent. Aucun agrégat : la version est celle de la ligne. L'XP
 * du sujet et le meilleur Elo se lisent dans {@link TopicProgress} et {@link DuelProgress}.
 *
 * @param xp           XP du duel dans son sujet
 * @param victoryBonus part de l'XP due à la victoire
 * @param rating       Elo après le duel, {@code null} tant que le duel n'est pas compté
 * @param ratingChange variation d'Elo (nulle si non classé)
 * @param rated        le duel a fait évoluer l'Elo
 * @param badges       badges débloqués par le duel, dans l'ordre d'arrivée
 */
@QueryModel
public record GameReward(
        GameIdentifier gameId,
        PlayerIdentifier playerId,
        Xp xp,
        Xp victoryBonus,
        @Nullable EloRating rating,
        EloChange ratingChange,
        boolean rated,
        List<Badge> badges,
        long version
) {

    public GameReward {
        badges = List.copyOf(badges);
    }

    public static GameReward empty(PlayerIdentifier playerId, GameIdentifier gameId) {
        return new GameReward(
                gameId,
                playerId,
                Xp.none(),
                Xp.none(),
                null,
                EloChange.none(),
                false,
                List.of(),
                -1);
    }

    public GameReward with(TopicProgressEvent.TopicXpAwardedEvent awarded) {
        return new GameReward(
                gameId,
                playerId,
                awarded.xp(),
                awarded.victoryBonus(),
                rating,
                ratingChange,
                rated,
                badges,
                version + 1);
    }

    public GameReward with(DuelProgressEvent.DuelRecordedEvent duel) {
        return new GameReward(
                gameId,
                playerId,
                xp,
                victoryBonus,
                duel.ratingAfter(),
                duel.ratingChange(),
                duel.rated(),
                badges,
                version + 1);
    }

    public GameReward with(BadgeProgressEvent.BadgeEarnedEvent earned) {
        List<Badge> all = new ArrayList<>(badges);
        all.add(earned.badge());
        return new GameReward(
                gameId,
                playerId,
                xp,
                victoryBonus,
                rating,
                ratingChange,
                rated,
                all,
                version + 1);
    }
}
