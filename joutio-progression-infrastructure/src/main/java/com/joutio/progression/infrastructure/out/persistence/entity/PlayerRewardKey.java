package com.joutio.progression.infrastructure.out.persistence.entity;

import com.joutio.progression.domain.model.RewardCode;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/** Clé composite. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PlayerRewardKey implements Serializable {

    private String playerId;
    private RewardCode rewardCode;
}
