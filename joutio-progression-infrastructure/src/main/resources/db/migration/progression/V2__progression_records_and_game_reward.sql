-- Joutio progression — records du domaine servis tels quels (ADR 0002, avenant du 2026-12-03) : version = séquence
-- du dernier événement de l'agrégat, récompense d'une partie en agrégat par joueur, plus aucun compteur de version.
-- Les versions existantes sont reprises de l'event store (domain_event_entry, schéma Axon V0 de la même base).

-- Progression par sujet : la version valait séquence + 1, elle vaut la séquence.
UPDATE public.topic_progress SET version = version - 1;

-- Progression en duel : sa version.
ALTER TABLE public.duel_progress ADD COLUMN version bigint NOT NULL DEFAULT 0;
UPDATE public.duel_progress d SET version = e.version
FROM (SELECT aggregate_identifier, max(sequence_number) AS version FROM domain_event_entry
      WHERE aggregate_identifier LIKE 'duel-progress:%' GROUP BY aggregate_identifier) e
WHERE e.aggregate_identifier = 'duel-progress:' || d.user_id;
ALTER TABLE public.duel_progress ALTER COLUMN version DROP DEFAULT;

-- Compteurs et badges : le record entier, joueur et version compris, en JSON.
UPDATE public.badge_progress b SET progress = b.progress || jsonb_build_object(
    'userId', b.user_id,
    'version', coalesce((SELECT max(sequence_number) FROM domain_event_entry
                         WHERE aggregate_identifier = 'badge-progress:' || b.user_id), 0));

-- Récompenses : chaque ligne à la séquence de son événement ; la version des récompenses est la plus haute.
ALTER TABLE public.player_reward ADD COLUMN version bigint NOT NULL DEFAULT 0;
UPDATE public.player_reward r SET version = e.version
FROM (SELECT aggregate_identifier, max(sequence_number) AS version FROM domain_event_entry
      WHERE aggregate_identifier LIKE 'reward-progress:%' GROUP BY aggregate_identifier) e
WHERE e.aggregate_identifier = 'reward-progress:' || r.user_id;
ALTER TABLE public.player_reward ALTER COLUMN version DROP DEFAULT;

-- Récompense d'une partie (GameRewardAggregate) : le record GameReward. Les lignes existantes, sans agrégat, gardent
-- l'historique (GetGamesXpQuery) et leur lecture.
ALTER TABLE public.game_reward RENAME COLUMN rating_delta TO elo_delta;
ALTER TABLE public.game_reward
    ADD COLUMN victory_bonus integer NOT NULL DEFAULT 0,
    ADD COLUMN peak_rating integer,
    ADD COLUMN rated_games integer NOT NULL DEFAULT 0,
    ADD COLUMN badges jsonb NOT NULL DEFAULT '[]'::jsonb,
    ADD COLUMN version bigint NOT NULL DEFAULT 0;
UPDATE public.game_reward SET victory_bonus = CASE WHEN bot_game THEN 0 ELSE GREATEST(0, xp - game_score) END;
UPDATE public.game_reward g SET badges = b.badges
FROM (SELECT user_id, game_id, jsonb_agg(badge ORDER BY earned_at, badge) AS badges FROM public.badge_unlock
      WHERE game_id IS NOT NULL GROUP BY user_id, game_id) b
WHERE b.user_id = g.user_id AND b.game_id = g.game_id;
ALTER TABLE public.game_reward
    DROP COLUMN topic_id,
    DROP COLUMN game_score,
    DROP COLUMN bot_game,
    ALTER COLUMN victory_bonus DROP DEFAULT,
    ALTER COLUMN rated_games DROP DEFAULT,
    ALTER COLUMN version DROP DEFAULT;

COMMENT ON COLUMN public.game_reward.badges IS 'Badges débloqués par la partie, dans l''ordre d''obtention (JSON)';

-- Compteurs de version remplacés par la séquence des agrégats.
DROP TABLE public.game_reward_version;
DROP TABLE public.live_version;
