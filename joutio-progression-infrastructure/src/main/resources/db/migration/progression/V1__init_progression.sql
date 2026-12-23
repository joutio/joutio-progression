-- Schéma de joutio-progression : migrations compressées à la remise à zéro de la prod (2026-12-23).
-- Tables Axon (V0) fournies par le SDK. Une évolution ajoute une migration V2, V3…

CREATE TABLE badge_progress (
    user_id character varying(255) NOT NULL,
    progress jsonb NOT NULL
);

CREATE TABLE badge_unlock (
    user_id character varying(255) NOT NULL,
    badge character varying(50) NOT NULL,
    earned_at timestamp with time zone NOT NULL,
    game_id character varying(255)
);

CREATE TABLE duel_progress (
    user_id character varying(255) NOT NULL,
    rating integer NOT NULL,
    peak_rating integer NOT NULL,
    rated_games integer NOT NULL,
    wins integer NOT NULL,
    draws integer NOT NULL,
    losses integer NOT NULL,
    current_win_streak integer NOT NULL,
    best_win_streak integer NOT NULL,
    best_score integer NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE game_reward (
    game_id character varying(255) NOT NULL,
    user_id character varying(255) NOT NULL,
    xp integer DEFAULT 0 NOT NULL,
    rating integer,
    rating_change integer DEFAULT 0 NOT NULL,
    rated boolean DEFAULT false NOT NULL,
    victory_bonus integer NOT NULL,
    badges jsonb DEFAULT '[]'::jsonb NOT NULL,
    version bigint NOT NULL,
    streak_day integer,
    mastery_tiers jsonb DEFAULT '[]'::jsonb NOT NULL
);

CREATE TABLE player_reward (
    user_id character varying(255) NOT NULL,
    reward_code character varying(64) NOT NULL,
    unlocked_at timestamp with time zone NOT NULL,
    version bigint NOT NULL,
    badge character varying(50) NOT NULL
);

CREATE TABLE progression_activity (
    user_id character varying(255) NOT NULL,
    current_streak integer DEFAULT 0 NOT NULL,
    longest_streak integer DEFAULT 0 NOT NULL,
    last_active_date date
);

CREATE TABLE progression_activity_day (
    user_id character varying(255) NOT NULL,
    activity_date date NOT NULL,
    games_count integer DEFAULT 0 NOT NULL
);

CREATE TABLE progression_activity_day_game (
    user_id character varying(255) NOT NULL,
    activity_date date NOT NULL,
    game_id character varying(255) NOT NULL
);

CREATE TABLE title_unlock (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    tier character varying(16) NOT NULL,
    unlocked_at timestamp with time zone NOT NULL
);

CREATE TABLE topic_progress (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    xp integer NOT NULL,
    games integer NOT NULL,
    version bigint NOT NULL
);

ALTER TABLE badge_progress
    ADD CONSTRAINT badge_progress_pkey PRIMARY KEY (user_id);

ALTER TABLE badge_unlock
    ADD CONSTRAINT badge_unlock_pkey PRIMARY KEY (user_id, badge);

ALTER TABLE duel_progress
    ADD CONSTRAINT duel_progress_pkey PRIMARY KEY (user_id);

ALTER TABLE game_reward
    ADD CONSTRAINT game_reward_pkey PRIMARY KEY (game_id, user_id);

ALTER TABLE player_reward
    ADD CONSTRAINT player_reward_pkey PRIMARY KEY (user_id, reward_code);

ALTER TABLE progression_activity_day_game
    ADD CONSTRAINT progression_activity_day_game_pkey PRIMARY KEY (user_id, activity_date, game_id);

ALTER TABLE progression_activity_day
    ADD CONSTRAINT progression_activity_day_pkey PRIMARY KEY (user_id, activity_date);

ALTER TABLE progression_activity
    ADD CONSTRAINT progression_activity_pkey PRIMARY KEY (user_id);

ALTER TABLE title_unlock
    ADD CONSTRAINT title_unlock_pkey PRIMARY KEY (user_id, topic_id, tier);

ALTER TABLE topic_progress
    ADD CONSTRAINT topic_progress_pkey PRIMARY KEY (user_id, topic_id);

CREATE INDEX game_reward_user_idx ON game_reward USING btree (user_id);

CREATE INDEX idx_progression_activity_day_game_user_date ON progression_activity_day_game USING btree (user_id, activity_date);

CREATE INDEX idx_title_unlock_user_date ON title_unlock USING btree (user_id, unlocked_at DESC);
