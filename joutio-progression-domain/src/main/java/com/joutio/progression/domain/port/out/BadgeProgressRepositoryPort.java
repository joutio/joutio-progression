package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.BadgeProgress;

import java.util.List;
import java.util.Map;

/** Port sortant - read model des compteurs et badges ({@code badge_progress}). */
public interface BadgeProgressRepositoryPort {

    void save(String userId, BadgeProgress progress);

    /** Badges des joueurs connus ; un joueur sans fait compté est absent. */
    Map<String, BadgeProgress> findAll(List<String> userIds);
}
