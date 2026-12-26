-- Pessimistic Offline Lock: at most one row, so at most one owner, per copy.
CREATE TABLE copy_lock (
    copy_id     BIGINT          PRIMARY KEY REFERENCES copy (id) ON DELETE CASCADE,
    owner       VARCHAR(100)    NOT NULL,
    expires_at  TIMESTAMPTZ     NOT NULL
);