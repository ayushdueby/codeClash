-- ============================================================
--  CodeClash  –  V1  Initial schema
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Users
CREATE TABLE users (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    username        VARCHAR(64) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    elo             INT         NOT NULL DEFAULT 1200,
    games_played    INT         NOT NULL DEFAULT 0,
    wins            INT         NOT NULL DEFAULT 0,
    losses          INT         NOT NULL DEFAULT 0,
    draws           INT         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Problems
CREATE TABLE problems (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(255) NOT NULL,
    difficulty          VARCHAR(16)  NOT NULL CHECK (difficulty IN ('EASY','MEDIUM','HARD')),
    statement_markdown  TEXT         NOT NULL,
    constraints         TEXT         NOT NULL,
    starter_code_java   TEXT         NOT NULL,
    hidden_judge_notes  TEXT         NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Matches
CREATE TABLE matches (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id          UUID        NOT NULL REFERENCES problems(id),
    player_white_id     UUID        NOT NULL REFERENCES users(id),
    player_black_id     UUID        NOT NULL REFERENCES users(id),
    status              VARCHAR(16) NOT NULL DEFAULT 'WAITING'
                            CHECK (status IN ('WAITING','IN_PROGRESS','JUDGING','COMPLETE','ABANDONED')),
    started_at          TIMESTAMPTZ,
    ended_at            TIMESTAMPTZ,
    winner_id           UUID        REFERENCES users(id),
    elo_delta_white     INT         NOT NULL DEFAULT 0,
    elo_delta_black     INT         NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Submissions
CREATE TABLE submissions (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    match_id            UUID        NOT NULL REFERENCES matches(id),
    user_id             UUID        NOT NULL REFERENCES users(id),
    code                TEXT        NOT NULL,
    language            VARCHAR(16) NOT NULL DEFAULT 'JAVA',
    submitted_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ai_correctness_score INT,
    ai_quality_score    INT,
    ai_total_score      INT,
    ai_feedback         TEXT,
    ai_verdict          VARCHAR(16)
);

CREATE INDEX idx_submissions_match_id ON submissions(match_id);
CREATE INDEX idx_submissions_user_id  ON submissions(user_id);
CREATE INDEX idx_matches_white        ON matches(player_white_id);
CREATE INDEX idx_matches_black        ON matches(player_black_id);
CREATE INDEX idx_users_elo            ON users(elo DESC);
