package com.joutio.progression.domain.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Les récompenses débloquées d'un joueur : l'état de {@code RewardProgressAggregate}, porté entier par chacun de ses
 * événements et servi tel quel par la ressource {@code rewards}. Le catalogue (récompense, badge qui la débloque) est
 * connu du client.
 *
 * @param rewards récompenses débloquées, les plus récentes d'abord
 * @param version séquence du dernier événement de l'agrégat (-1 : aucune récompense)
 */
public record PlayerRewards(String userId, List<RewardGrant> rewards, long version) {

    public PlayerRewards {
        rewards = rewards == null ? List.of() : rewards.stream()
                .sorted(Comparator.comparing(RewardGrant::unlockedAt).reversed().thenComparing(RewardGrant::code))
                .toList();
    }

    /** Aucune récompense : version -1. */
    public static PlayerRewards empty(String userId) {
        return new PlayerRewards(userId, List.of(), -1);
    }

    public boolean has(RewardCode code) {
        return rewards.stream().anyMatch(reward -> reward.code() == code);
    }

    /** Les récompenses avec {@code grant} en plus, à la version donnée. */
    public PlayerRewards with(RewardGrant grant, long version) {
        List<RewardGrant> all = new ArrayList<>(rewards);
        all.add(grant);
        return new PlayerRewards(userId, all, version);
    }
}
