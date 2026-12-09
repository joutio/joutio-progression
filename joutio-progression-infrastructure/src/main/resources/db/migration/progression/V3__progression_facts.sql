-- ADR 0004 : les agrégats de progression émettent des faits (XP gagnée, duel compté, faits comptés pour les badges),
-- la récompense d'un duel et les récompenses deviennent des projections. L'event store change de forme : la base
-- repart de zéro, les read models sont vidés et rejoués.

TRUNCATE public.topic_progress,
    public.duel_progress,
    public.badge_progress,
    public.game_reward,
    public.title_unlock,
    public.badge_unlock,
    public.player_reward,
    public.progression_activity,
    public.progression_activity_day,
    public.progression_activity_day_game;

-- Récompense d'un duel : l'XP du sujet et le meilleur Elo se lisent dans leurs ressources.
ALTER TABLE public.game_reward RENAME COLUMN elo_delta TO rating_change;
ALTER TABLE public.game_reward
    DROP COLUMN topic_xp,
    DROP COLUMN peak_rating,
    DROP COLUMN rated_games;

-- Une récompense est débloquée par un badge.
ALTER TABLE public.player_reward DROP COLUMN source;
ALTER TABLE public.player_reward ADD COLUMN badge character varying(50) NOT NULL;
