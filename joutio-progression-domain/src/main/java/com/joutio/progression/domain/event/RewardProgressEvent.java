package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;

import java.time.Instant;

/** Les récompenses définitives d'un joueur. */
public interface RewardProgressEvent {

    record RewardGrantedEvent(String userId, RewardCode rewardCode, RewardSource source, Instant unlockedAt)
            implements RewardProgressEvent {
    }
}
