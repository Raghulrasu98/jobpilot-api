-- ============================================================
--  JobPilot – Database Schema
--  PostgreSQL 15+
--  Railway.app compatible
-- ============================================================

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100)        NOT NULL,
    email         VARCHAR(150)        NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    google_id     VARCHAR(100),
    avatar_url    VARCHAR(500),
    plan          VARCHAR(20)         NOT NULL DEFAULT 'free',   -- free | premium
    created_at    TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Job Applications ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS applications (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT              NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    company        VARCHAR(150)        NOT NULL,
    role           VARCHAR(150)        NOT NULL,
    location       VARCHAR(100),
    job_url        VARCHAR(1000),
    source         VARCHAR(50),        -- linkedin | naukri | indeed | internshala | manual
    status         VARCHAR(30)         NOT NULL DEFAULT 'applied',
                                       -- applied | interview | offer | rejected | wishlist | withdrawn
    salary_range   VARCHAR(80),
    applied_date   DATE                NOT NULL DEFAULT CURRENT_DATE,
    updated_at     TIMESTAMP           NOT NULL DEFAULT NOW(),
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Application Notes ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notes (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT              NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    content        TEXT                NOT NULL,
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Interview Rounds ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS interview_rounds (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT              NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    round_type     VARCHAR(50),        -- hr | technical | assignment | final | group_discussion
    scheduled_at   TIMESTAMP,
    outcome        VARCHAR(30),        -- pending | passed | failed
    notes          TEXT,
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Reminders ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS reminders (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT              NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    user_id        BIGINT              NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    remind_at      TIMESTAMP           NOT NULL,
    message        VARCHAR(500),
    channel        VARCHAR(20)         NOT NULL DEFAULT 'email', -- email | whatsapp | push
    sent           BOOLEAN             NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Contacts (People at companies) ──────────────────────────
CREATE TABLE IF NOT EXISTS contacts (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT              NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    name           VARCHAR(100)        NOT NULL,
    designation    VARCHAR(100),
    email          VARCHAR(150),
    linkedin_url   VARCHAR(500),
    notes          TEXT,
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Extension Sync Log (Browser extension auto-captures) ────
CREATE TABLE IF NOT EXISTS sync_log (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT              NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    source         VARCHAR(50)         NOT NULL,  -- linkedin | naukri | indeed
    raw_payload    JSONB,
    status         VARCHAR(20)         NOT NULL DEFAULT 'pending', -- pending | processed | duplicate | failed
    created_at     TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- ── Indexes ──────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_applications_user_id     ON applications(user_id);
CREATE INDEX IF NOT EXISTS idx_applications_status      ON applications(status);
CREATE INDEX IF NOT EXISTS idx_applications_source      ON applications(source);
CREATE INDEX IF NOT EXISTS idx_applications_applied_date ON applications(applied_date);
CREATE INDEX IF NOT EXISTS idx_reminders_remind_at      ON reminders(remind_at) WHERE sent = FALSE;
CREATE INDEX IF NOT EXISTS idx_notes_application_id     ON notes(application_id);
CREATE INDEX IF NOT EXISTS idx_sync_log_user_id         ON sync_log(user_id);
CREATE INDEX IF NOT EXISTS idx_sync_log_status          ON sync_log(status);

-- ── Auto-update updated_at ───────────────────────────────────
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

CREATE OR REPLACE TRIGGER trg_applications_updated_at
    BEFORE UPDATE ON applications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
