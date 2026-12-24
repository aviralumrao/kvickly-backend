CREATE TABLE worker_verifications
(
    id                  UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    worker_id           UUID         NOT NULL REFERENCES worker_profiles (user_id) ON DELETE CASCADE,
    provider            VARCHAR(32)  NOT NULL,
    provider_request_id UUID         NOT NULL UNIQUE,
    status              VARCHAR(32)  NOT NULL,
    consented_scopes    VARCHAR(64),
    verified_name       VARCHAR(128),
    verified_dob        DATE,
    verified_gender     VARCHAR(16),
    masked_aadhaar      VARCHAR(32),
    signature_verified  BOOLEAN,
    rejection_reason    VARCHAR(255),
    valid_upto          TIMESTAMPTZ  NOT NULL,
    completed_at        TIMESTAMPTZ,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_worker_verifications_worker_id ON worker_verifications (worker_id);
CREATE INDEX idx_worker_verifications_worker_created ON worker_verifications (worker_id, created_at DESC);
