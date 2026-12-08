package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.BadgeProgress;

import java.util.Optional;

/** Port sortant - read model des compteurs et badges ({@code badge_progress}). */
public interface BadgeProgressRepositoryPort {

    void save(BadgeProgress progress);

    /** Vide pour un joueur sans fait compté. */
    Optional<BadgeProgress> find(String userId);
}
