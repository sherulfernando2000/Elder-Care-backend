-- ============================================================
-- V1__init_schema.sql
-- Initial schema for the Eldercare research platform
-- All timestamps stored as UTC (TIMESTAMPTZ)
-- ============================================================

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(60)  NOT NULL UNIQUE,
    email       VARCHAR(120) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(120) NOT NULL,
    role        VARCHAR(20)  NOT NULL,          -- SENIOR | CAREGIVER | PHARMACY | ADMIN
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Medicine Reminders ────────────────────────────────────────
CREATE TABLE reminders (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES users(id),
    medicine_name   VARCHAR(120) NOT NULL,
    dosage          VARCHAR(60),
    reminder_time   TIME         NOT NULL,
    frequency       VARCHAR(40)  NOT NULL,       -- DAILY | WEEKLY | AS_NEEDED
    notes           TEXT,
    taken           BOOLEAN      NOT NULL DEFAULT FALSE,
    taken_at        TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Pharmacy Requests ─────────────────────────────────────────
CREATE TABLE pharmacy_requests (
    id              BIGSERIAL PRIMARY KEY,
    requester_id    BIGINT       NOT NULL REFERENCES users(id),
    medicine_name   VARCHAR(120) NOT NULL,
    quantity        INTEGER      NOT NULL,
    request_type    VARCHAR(20)  NOT NULL,       -- ORDER | REFILL
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING',  -- PENDING | PROCESSING | READY | DELIVERED | CANCELLED
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Caregiver Bookings ────────────────────────────────────────
CREATE TABLE bookings (
    id              BIGSERIAL PRIMARY KEY,
    senior_id       BIGINT       NOT NULL REFERENCES users(id),
    caregiver_id    BIGINT       NOT NULL REFERENCES users(id),
    scheduled_at    TIMESTAMPTZ  NOT NULL,
    duration_mins   INTEGER      NOT NULL DEFAULT 60,
    service_type    VARCHAR(60)  NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED | COMPLETED | CANCELLED
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Emergency Requests ────────────────────────────────────────
-- Intentionally lightweight – fast insert, minimal columns
CREATE TABLE emergency_requests (
    id              BIGSERIAL PRIMARY KEY,
    requester_id    BIGINT      NOT NULL REFERENCES users(id),
    alert_type      VARCHAR(40) NOT NULL,        -- FALL | MEDICAL | FIRE | OTHER
    location        VARCHAR(200),
    status          VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- OPEN | ACKNOWLEDGED | RESOLVED
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at     TIMESTAMPTZ
);

-- ── Health Notifications ──────────────────────────────────────
CREATE TABLE notifications (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES users(id),
    title           VARCHAR(200) NOT NULL,
    body            TEXT         NOT NULL,
    category        VARCHAR(40)  NOT NULL,       -- REMINDER | PHARMACY | BOOKING | EMERGENCY | GENERAL
    is_read         BOOLEAN      NOT NULL DEFAULT FALSE,
    read_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ── Indexes ───────────────────────────────────────────────────
CREATE INDEX idx_reminders_user       ON reminders(user_id);
CREATE INDEX idx_pharmacy_requester   ON pharmacy_requests(requester_id);
CREATE INDEX idx_bookings_senior      ON bookings(senior_id);
CREATE INDEX idx_bookings_caregiver   ON bookings(caregiver_id);
CREATE INDEX idx_emergency_requester  ON emergency_requests(requester_id);
CREATE INDEX idx_emergency_status     ON emergency_requests(status);
CREATE INDEX idx_notifications_user   ON notifications(user_id);
CREATE INDEX idx_notifications_unread ON notifications(user_id, is_read) WHERE is_read = FALSE;
