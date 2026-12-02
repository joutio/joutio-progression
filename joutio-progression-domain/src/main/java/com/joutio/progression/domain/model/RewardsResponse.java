package com.joutio.progression.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Les récompenses d'un joueur en ressource privée ({@link com.joutio.progression.domain.query.RewardQuery.GetRewardsQuery}) :
 * tout le catalogue, débloquées d'abord, chacune avec sa condition. Émises entières à chaque déblocage.
 *
 * @param version compteur de la ressource
 */
public record RewardsResponse(String userId, List<RewardResponse> rewards, long version) {

    /** Une récompense du catalogue : débloquée ou non, et le badge qui la débloque. */
    public record RewardResponse(
            String code,
            boolean unlocked,
            @Nullable Instant unlockedAt,
            @Nullable String source,
            String badgeCode,
            String badgeLabel,
            int target
    ) {
    }

    public static RewardsResponse of(PlayerRewards playerRewards, long version) {
        Map<RewardCode, RewardGrant> grants = playerRewards.rewards().stream()
                .collect(Collectors.toMap(RewardGrant::code, Function.identity(), (first, _) -> first));
        List<RewardResponse> rewards = RewardRules.catalog().stream()
                .map(definition -> {
                    RewardGrant grant = grants.get(definition.code());
                    return new RewardResponse(
                            definition.code().name(),
                            grant != null,
                            grant == null ? null : grant.unlockedAt(),
                            grant == null ? null : grant.source().name(),
                            definition.badge().name(),
                            definition.badge().label(),
                            definition.badge().target());
                })
                .sorted(Comparator.comparing(RewardResponse::unlocked).reversed().thenComparing(RewardResponse::code))
                .toList();
        return new RewardsResponse(playerRewards.userId(), rewards, version);
    }
}
