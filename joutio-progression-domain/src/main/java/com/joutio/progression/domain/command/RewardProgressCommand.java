package com.joutio.progression.domain.command;

import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.Instant;

/** Les récompenses définitives d'un joueur, identifiées par {@code reward-progress:<userId>}. */
public interface RewardProgressCommand {

    static String rewardProgressId(String userId) {
        return "reward-progress:" + userId;
    }

    /** Accorde une récompense, idempotent. */
    record GrantRewardCommand(@TargetAggregateIdentifier String rewardProgressId, String userId, RewardCode rewardCode,
                              RewardSource source, Instant unlockedAt) implements RewardProgressCommand {

        public static GrantRewardCommand of(String userId, RewardCode rewardCode, RewardSource source,
                                            Instant unlockedAt) {
            return new GrantRewardCommand(RewardProgressCommand.rewardProgressId(userId), userId, rewardCode, source,
                    unlockedAt);
        }
    }
}
