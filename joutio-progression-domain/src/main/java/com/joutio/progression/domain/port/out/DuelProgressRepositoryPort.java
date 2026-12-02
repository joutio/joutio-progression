package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.DuelProgress;

import java.util.List;
import java.util.Map;

/** Port sortant - read model de la progression en duel ({@code duel_progress}). */
public interface DuelProgressRepositoryPort {

    void save(String userId, DuelProgress progress);

    /** Progression des joueurs connus ; un joueur sans duel humain est absent. */
    Map<String, DuelProgress> findAll(List<String> userIds);
}
