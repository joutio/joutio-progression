package com.joutio.progression.domain.query;

import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardRules;
import org.jmolecules.architecture.cqrs.QueryModel;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Les récompenses débloquées d'un joueur ({@code GetRewardsQuery}), tirées de ses badges ({@link RewardRules}) par la
 * projection. Aucun agrégat : la version est celle de la ligne. Le catalogue est connu du client.
 *
 * @param rewards récompenses débloquées, les plus récentes d'abord
 * @param version version de la ligne (-1 : aucune récompense)
 */
@QueryModel
public record PlayerRewards(PlayerIdentifier playerId, List<RewardGrant> rewards, long version) {

    public PlayerRewards {
        rewards = rewards.stream()
                .sorted(Comparator.comparing(RewardGrant::unlockedAt).reversed().thenComparing(RewardGrant::code))
                .toList();
    }

    public static PlayerRewards initial(PlayerIdentifier playerId) {
        return new PlayerRewards(playerId, List.of(), -1);
    }

    /** Les récompenses après un badge acquis, vide s'il n'en débloque aucune nouvelle. */
    public Optional<PlayerRewards> afterBadge(Badge badge, Instant earnedAt) {
        Optional<RewardCode> unlocked = RewardRules.forBadge(badge);
        if (unlocked.isEmpty() || contains(unlocked.get())) {
            return Optional.empty();
        }
        List<RewardGrant> all = new ArrayList<>(rewards);
        all.add(new RewardGrant(unlocked.get(), badge, earnedAt));
        return Optional.of(new PlayerRewards(playerId, all, version + 1));
    }

    private boolean contains(RewardCode code) {
        for (RewardGrant grant : rewards) {
            if (grant.code() == code) {
                return true;
            }
        }
        return false;
    }
}
