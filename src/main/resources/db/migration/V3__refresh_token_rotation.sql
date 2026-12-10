ALTER TABLE refresh_tokens ADD COLUMN rotated_at TIMESTAMPTZ;
ALTER TABLE refresh_tokens ADD COLUMN replaced_by_hash VARCHAR(64);
ALTER TABLE refresh_tokens ADD COLUMN family_expires_at TIMESTAMPTZ NOT NULL DEFAULT NOW() + INTERVAL '90 days';

CREATE INDEX idx_refresh_tokens_replaced_by_hash ON refresh_tokens (replaced_by_hash);
