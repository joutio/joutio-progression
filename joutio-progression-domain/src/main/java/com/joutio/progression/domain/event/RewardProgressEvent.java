package com.joutio.progression.domain.event;

import com.joutio.progression.domain.model.PlayerRewards;
import com.joutio.progression.domain.model.RewardCode;
import com.joutio.progression.domain.model.RewardSource;

import java.time.Instant;

/**
 * Les récompenses définitives d'un joueur. Chaque événement porte les récompenses entières après lui
 * ({@code rewards}, à sa version) : le client les applique telles quelles à la ressource {@code rewards}.
 */
public sealed interface RewardProgressEvent {

    String userId();

    /** Une récompense accordée, et les récompenses entières après elle. */
    record RewardGrantedEvent(String userId, RewardCode rewardCode, RewardSource source, Instant unlockedAt,
                              PlayerRewards rewards) implements RewardProgressEvent {
    }
}
