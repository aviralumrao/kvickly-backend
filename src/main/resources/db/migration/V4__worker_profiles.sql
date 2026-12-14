CREATE TABLE worker_profiles
(
    user_id                 UUID PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    availability_status     VARCHAR(16)   NOT NULL DEFAULT 'OFFLINE',
    verification_status     VARCHAR(32)   NOT NULL DEFAULT 'PENDING',
    gender                  VARCHAR(16)   NOT NULL,
    date_of_birth           DATE          NOT NULL,
    profile_picture_url     VARCHAR(2048) NOT NULL,
    alternate_mobile_number VARCHAR(10),
    email_id                VARCHAR(254),
    bio                     VARCHAR(500),
    verified_at             TIMESTAMPTZ,
    service_area            VARCHAR,
    address                 VARCHAR(200),
    city                    VARCHAR(100),
    state                   VARCHAR(100),
    pincode                 VARCHAR(6),
    rating                  NUMERIC(3, 2)  NOT NULL DEFAULT 0.00,
    services_completed      INTEGER        NOT NULL DEFAULT 0,
    services_rejected       INTEGER        NOT NULL DEFAULT 0,
    services_accepted       INTEGER        NOT NULL DEFAULT 0,
    total_earning           DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at              TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_worker_profiles_city ON worker_profiles (city);
CREATE INDEX idx_worker_profiles_availability ON worker_profiles (availability_status);
