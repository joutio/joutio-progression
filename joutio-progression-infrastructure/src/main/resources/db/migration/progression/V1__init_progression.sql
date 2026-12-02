-- Joutio progression — schéma complet.
-- V1 unique avant l'ouverture publique : toute évolution modifie ce fichier et impose une remise à zéro
-- de la base (docs/backend/conventions.md, section Base de données).

-- Progression par sujet (TopicProgressAggregate) : version = nombre d'événements de l'agrégat.
CREATE TABLE public.topic_progress (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    xp integer NOT NULL,
    games integer NOT NULL,
    version bigint NOT NULL,
    PRIMARY KEY (user_id, topic_id)
);

-- Progression en duel (DuelProgressAggregate).
CREATE TABLE public.duel_progress (
    user_id character varying(255) PRIMARY KEY,
    rating integer NOT NULL,
    peak_rating integer NOT NULL,
    rated_games integer NOT NULL,
    wins integer NOT NULL,
    draws integer NOT NULL,
    losses integer NOT NULL,
    current_win_streak integer NOT NULL,
    best_win_streak integer NOT NULL,
    best_score integer NOT NULL
);

-- Compteurs et badges (BadgeProgressAggregate), état entier en JSON.
CREATE TABLE public.badge_progress (
    user_id character varying(255) PRIMARY KEY,
    progress jsonb NOT NULL
);

-- Ce qu'une partie a rapporté à chaque joueur (récompense du duel, historique).
CREATE TABLE public.game_reward (
    game_id character varying(255) NOT NULL,
    user_id character varying(255) NOT NULL,
    topic_id character varying(255),
    xp integer NOT NULL DEFAULT 0,
    game_score integer NOT NULL DEFAULT 0,
    bot_game boolean NOT NULL DEFAULT false,
    topic_xp integer NOT NULL DEFAULT 0,
    rating integer,
    rating_delta integer NOT NULL DEFAULT 0,
    rated boolean NOT NULL DEFAULT false,
    PRIMARY KEY (game_id, user_id)
);
CREATE INDEX game_reward_user_idx ON public.game_reward (user_id);

CREATE TABLE public.game_reward_version (
    game_id character varying(255) PRIMARY KEY,
    version bigint NOT NULL
);

-- Version des ressources calculées (progression, récompenses), par joueur.
CREATE TABLE public.live_version (
    view character varying(64) NOT NULL,
    user_id character varying(255) NOT NULL,
    version bigint NOT NULL,
    PRIMARY KEY (view, user_id)
);
CREATE INDEX live_version_user_idx ON public.live_version (user_id);

-- Déblocages datés : la date la plus ancienne est gardée.
CREATE TABLE public.title_unlock (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    tier character varying(16) NOT NULL,
    unlocked_at timestamp with time zone NOT NULL,
    PRIMARY KEY (user_id, topic_id, tier)
);
CREATE INDEX idx_title_unlock_user_date ON public.title_unlock (user_id, unlocked_at DESC);

CREATE TABLE public.badge_unlock (
    user_id character varying(255) NOT NULL,
    badge character varying(50) NOT NULL,
    earned_at timestamp with time zone NOT NULL,
    game_id character varying(255),
    PRIMARY KEY (user_id, badge)
);

CREATE TABLE public.player_reward (
    user_id character varying(255) NOT NULL,
    reward_code character varying(64) NOT NULL,
    source character varying(32) NOT NULL,
    unlocked_at timestamp with time zone NOT NULL,
    PRIMARY KEY (user_id, reward_code)
);

-- Activité journalière (calendrier, série de jours joués), duels humains.
CREATE TABLE public.progression_activity (
    user_id character varying(255) PRIMARY KEY,
    current_streak integer DEFAULT 0 NOT NULL,
    longest_streak integer DEFAULT 0 NOT NULL,
    last_active_date date
);

CREATE TABLE public.progression_activity_day (
    user_id character varying(255) NOT NULL,
    activity_date date NOT NULL,
    games_count integer DEFAULT 0 NOT NULL,
    PRIMARY KEY (user_id, activity_date)
);

CREATE TABLE public.progression_activity_day_game (
    user_id character varying(255) NOT NULL,
    activity_date date NOT NULL,
    game_id character varying(255) NOT NULL,
    PRIMARY KEY (user_id, activity_date, game_id)
);
CREATE INDEX idx_progression_activity_day_game_user_date ON public.progression_activity_day_game (user_id, activity_date);
