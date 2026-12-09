package com.joutio.progression.domain.model;

/**
 * Constantes de l'Elo : départ à {@value #INITIAL_RATING}, facteur K fixe dès le premier duel classé, plafond
 * anti-farm par adversaire et par jour. L'Elo mesure la compétence en duel ; l'XP de sujet en reste indépendante.
 */
public final class EloRules {

    public static final int INITIAL_RATING = 200;
    public static final int K_FACTOR = 20;

    /** Nombre maximum de duels classés contre le même adversaire, par jour local. */
    public static final int DAILY_OPPONENT_CAP = 2;

    private EloRules() {
    }
}
