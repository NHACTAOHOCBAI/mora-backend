-- Schema DDL for MORA Backend
CREATE TABLE IF NOT EXISTS ai_chat_turns (
    user_id BIGINT NOT NULL,
    space_id BIGINT NOT NULL,
    request_id VARCHAR(36) NOT NULL,
    content_hash VARCHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL,
    response_json TEXT,
    PRIMARY KEY (user_id, space_id, request_id)
);
ALTER TABLE ai_chat_turns ADD COLUMN IF NOT EXISTS attempt_id VARCHAR(36);
ALTER TABLE ai_chat_turns ADD COLUMN IF NOT EXISTS lease_expires_at TIMESTAMP WITH TIME ZONE;
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    avatar_url VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS spaces (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    avatar_url VARCHAR(255),
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS space_members (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(space_id, user_id)
);

CREATE TABLE IF NOT EXISTS space_invitations (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    inviter_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    invite_code VARCHAR(64) NOT NULL UNIQUE,
    invite_email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'EDITOR',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS space_member_invitations (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    inviter_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    invitee_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL DEFAULT 'EDITOR',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_member_invites_invitee_status ON space_member_invitations (invitee_id, status);

-- Compatibility migration: earlier local schemas required an invitee for every
-- invitation. Shareable invitation links intentionally do not have one.
ALTER TABLE space_invitations ALTER COLUMN invitee_id DROP NOT NULL;

CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    uploader_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_size BIGINT,
    mime_type VARCHAR(100),
    total_pages INT DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS document_pages (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    page_number INT NOT NULL,
    text TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT REFERENCES spaces(id) ON DELETE CASCADE,
    document_id BIGINT REFERENCES documents(id) ON DELETE SET NULL,
    sender_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    message_type VARCHAR(20) NOT NULL DEFAULT 'SPACE',
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    citations TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS study_sets (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    created_by_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS study_set_documents (
    id BIGSERIAL PRIMARY KEY,
    study_set_id BIGINT NOT NULL REFERENCES study_sets(id) ON DELETE CASCADE,
    document_id BIGINT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    UNIQUE(study_set_id, document_id)
);

CREATE TABLE IF NOT EXISTS flashcards (
    id BIGSERIAL PRIMARY KEY,
    study_set_id BIGINT NOT NULL REFERENCES study_sets(id) ON DELETE CASCADE,
    front TEXT NOT NULL, back TEXT NOT NULL,
    document_id BIGINT, document_name VARCHAR(255), page_number INT, source_quote TEXT
);

CREATE TABLE IF NOT EXISTS quiz_questions (
    id BIGSERIAL PRIMARY KEY,
    study_set_id BIGINT NOT NULL REFERENCES study_sets(id) ON DELETE CASCADE,
    question TEXT NOT NULL, options_json TEXT NOT NULL, correct_option_index INT NOT NULL,
    explanation TEXT NOT NULL, document_id BIGINT, document_name VARCHAR(255), page_number INT, source_quote TEXT
);

-- Remove obsolete account handle on existing installations (no cascading deletes).
ALTER TABLE users DROP COLUMN IF EXISTS username;

-- Account settings. Session-aware JWTs require users to sign in once after upgrade.
ALTER TABLE users ADD COLUMN IF NOT EXISTS email_verified_at TIMESTAMP;
CREATE TABLE IF NOT EXISTS user_sessions (
    id UUID PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    impersonation BOOLEAN NOT NULL DEFAULT FALSE,
    device VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL,
    last_active_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS idx_user_sessions_active ON user_sessions(user_id, revoked_at, expires_at);

CREATE TABLE IF NOT EXISTS user_preferences (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    theme VARCHAR(16) NOT NULL DEFAULT 'SYSTEM',
    space_invitation BOOLEAN NOT NULL DEFAULT TRUE,
    space_members BOOLEAN NOT NULL DEFAULT TRUE,
    document_ready BOOLEAN NOT NULL DEFAULT TRUE,
    document_failed BOOLEAN NOT NULL DEFAULT TRUE,
    study_sets BOOLEAN NOT NULL DEFAULT TRUE,
    ai_quota BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS email_verification_tokens (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) UNIQUE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    invalidated_at TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS idx_email_verification_user ON email_verification_tokens(user_id, created_at);

ALTER TABLE users ADD COLUMN IF NOT EXISTS credential_version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS plan_tier VARCHAR(20) NOT NULL DEFAULT 'FREE';
ALTER TABLE users ADD COLUMN IF NOT EXISTS downgrade_blocked BOOLEAN;
ALTER TABLE users ADD COLUMN IF NOT EXISTS scheduled_plan_tier VARCHAR(20);
ALTER TABLE users ADD COLUMN IF NOT EXISTS plan_period_started_at TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS plan_period_ends_at TIMESTAMP;
UPDATE users SET plan_period_started_at = COALESCE(plan_period_started_at, created_at, CURRENT_TIMESTAMP),
  plan_period_ends_at = COALESCE(plan_period_ends_at, COALESCE(created_at, CURRENT_TIMESTAMP) + INTERVAL '1 month');

-- Legal consent for the published Terms of Use and Privacy Policy.
ALTER TABLE users ADD COLUMN IF NOT EXISTS terms_accepted_version VARCHAR(20);
ALTER TABLE users ADD COLUMN IF NOT EXISTS terms_accepted_at TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS privacy_accepted_version VARCHAR(20);
ALTER TABLE users ADD COLUMN IF NOT EXISTS privacy_accepted_at TIMESTAMP;

-- Safe, user-facing failure metadata for the admin operations console.
ALTER TABLE documents ADD COLUMN IF NOT EXISTS failure_code VARCHAR(80);
ALTER TABLE documents ADD COLUMN IF NOT EXISTS failure_message VARCHAR(500);
ALTER TABLE documents ADD COLUMN IF NOT EXISTS failed_at TIMESTAMP;

-- Dashboard "Tiếp tục học": retain a lightweight timestamp for recent activity.
ALTER TABLE spaces ADD COLUMN IF NOT EXISTS last_activity_at TIMESTAMP;
UPDATE spaces SET last_activity_at = COALESCE(last_activity_at, updated_at, created_at);
CREATE INDEX IF NOT EXISTS idx_spaces_last_activity_at ON spaces (last_activity_at DESC);

-- Invitation links are shareable. Named recipients are managed by direct member addition.
DROP INDEX IF EXISTS idx_space_invitations_recipient_pending;
ALTER TABLE space_invitations DROP COLUMN IF EXISTS invite_email;

-- Debug-only AI prompt data must never persist or be exposed to users.
ALTER TABLE chat_messages DROP COLUMN IF EXISTS condensed_question;
ALTER TABLE chat_messages DROP COLUMN IF EXISTS prompt_sent;

CREATE TABLE IF NOT EXISTS ai_usage_events (
    id BIGSERIAL PRIMARY KEY,
    operation VARCHAR(64) NOT NULL,
    model VARCHAR(128) NOT NULL,
    input_tokens BIGINT NOT NULL DEFAULT 0,
    output_tokens BIGINT NOT NULL DEFAULT 0,
    cached_input_tokens BIGINT NOT NULL DEFAULT 0,
    total_tokens BIGINT NOT NULL DEFAULT 0,
    estimated_cost_vnd NUMERIC(18, 2) NOT NULL DEFAULT 0,
    pricing_version VARCHAR(32),
    space_id BIGINT,
    document_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ai_usage_created_at ON ai_usage_events (created_at);
CREATE INDEX IF NOT EXISTS idx_ai_usage_operation ON ai_usage_events (operation);
ALTER TABLE ai_usage_events ADD COLUMN IF NOT EXISTS user_id BIGINT;
CREATE INDEX IF NOT EXISTS idx_ai_usage_user_created_at ON ai_usage_events (user_id, created_at);

CREATE TABLE IF NOT EXISTS plan_upgrade_requests (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES users(id),
    current_plan VARCHAR(20) NOT NULL, requested_plan VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL,
    reviewed_by BIGINT REFERENCES users(id), reviewed_at TIMESTAMP,
    rejection_reason VARCHAR(500), cancelled_at TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS one_pending_upgrade_per_user
    ON plan_upgrade_requests(user_id) WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS upgrade_queue ON plan_upgrade_requests(status, created_at, id);

CREATE TABLE IF NOT EXISTS plan_change_history (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL, from_plan VARCHAR(20),
    to_plan VARCHAR(20) NOT NULL, source VARCHAR(30) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS space_notes (
    id BIGSERIAL PRIMARY KEY,
    space_id BIGINT NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    created_by_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    title VARCHAR(160) NOT NULL,
    revision BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL
);

ALTER TABLE space_notes ADD COLUMN IF NOT EXISTS message_id BIGINT;
ALTER TABLE space_notes ADD COLUMN IF NOT EXISTS document_id BIGINT;
ALTER TABLE space_notes ADD COLUMN IF NOT EXISTS page_number INTEGER;
CREATE UNIQUE INDEX IF NOT EXISTS uq_note_message ON space_notes(space_id, message_id);
CREATE UNIQUE INDEX IF NOT EXISTS uq_note_page ON space_notes(space_id, document_id, page_number);
CREATE INDEX IF NOT EXISTS idx_space_notes_updated ON space_notes(space_id, updated_at);

CREATE TABLE IF NOT EXISTS space_note_updates (
    id BIGSERIAL PRIMARY KEY,
    note_id BIGINT NOT NULL REFERENCES space_notes(id) ON DELETE CASCADE,
    revision BIGINT NOT NULL,
    update_id UUID NOT NULL,
    payload BYTEA NOT NULL,
    UNIQUE (note_id, revision),
    UNIQUE (note_id, update_id)
);

ALTER TABLE notifications DROP CONSTRAINT IF EXISTS notifications_type_check;
ALTER TABLE notifications ADD CONSTRAINT notifications_type_check CHECK (type IN (
    'SPACE_INVITATION', 'SPACE_MEMBER_JOINED', 'SPACE_MEMBER_LEFT', 'SPACE_MEMBER_REMOVED',
    'DOCUMENT_READY', 'DOCUMENT_FAILED', 'FLASHCARD_CREATED', 'QUIZ_CREATED',
    'PLAN_REQUESTED', 'PLAN_APPROVED', 'PLAN_REJECTED',
    'AI_QUOTA_WARNING', 'AI_QUOTA_EXHAUSTED', 'ADMIN_SPACE_NOTICE', 'ADMIN_DOCUMENT_NOTICE'
));
