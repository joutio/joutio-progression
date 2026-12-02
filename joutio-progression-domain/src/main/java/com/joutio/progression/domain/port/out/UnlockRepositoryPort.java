package com.joutio.progression.domain.port.out;

import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.PlayerUnlocks;
import com.joutio.progression.domain.model.TitleUnlock;


/**
 * Persistance du read model des déblocages (titres et badges datés).
 *
 * <p>Les écritures sont idempotentes : un déblocage déjà connu garde sa date la plus ancienne.</p>
 */
public interface UnlockRepositoryPort {

    void saveTitle(TitleUnlock unlock);

    void saveBadge(BadgeUnlock unlock);

    /** Déblocages d'un joueur ; vide s'il n'en a aucun. */
    PlayerUnlocks findByUserId(String userId);

    /** Vide le read model (reset du processeur). */
    void deleteAll();
}
