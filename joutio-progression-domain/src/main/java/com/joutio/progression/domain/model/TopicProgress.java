package com.joutio.progression.domain.model;

/**
 * Progression d'un joueur dans un sujet : XP cumulée et parties humaines jouées. L'état de
 * {@code TopicProgressAggregate}, porté entier par chacun de ses événements et servi tel quel par la ressource
 * {@code topic-progress} ; un entraînement contre le bot ne rapporte aucune XP et ne compte pas comme partie.
 *
 * @param xp      XP du joueur dans le sujet ; le client en tire le palier de maîtrise
 * @param games   parties humaines du joueur dans le sujet
 * @param version séquence du dernier événement de l'agrégat (-1 : sujet jamais joué)
 */
public record TopicProgress(
        String userId,
        String topicId,
        int xp,
        int games,
        long version
) {

    /** Un sujet jamais joué : 0 XP, version -1. */
    public static TopicProgress initial(String userId, String topicId) {
        return new TopicProgress(userId, topicId, 0, 0, -1);
    }

    /** La progression après une partie : {@code gameXp} gagnée, partie humaine ou entraînement. */
    public TopicProgress after(int gameXp, boolean humanGame) {
        return new TopicProgress(userId, topicId, xp + gameXp, games + (humanGame ? 1 : 0), version);
    }

    /** La même progression, au joueur, au sujet et à la version donnés. */
    public TopicProgress at(String userId, String topicId, long version) {
        return new TopicProgress(userId, topicId, xp, games, version);
    }

    /** Palier de maîtrise atteint dans ce sujet. */
    public MasteryTier tier() {
        return MasteryTier.tierFor(xp);
    }
}
