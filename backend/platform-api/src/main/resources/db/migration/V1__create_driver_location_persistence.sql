CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE driver_devices (
    id UUID PRIMARY KEY,
    driver_id UUID NOT NULL,
    platform VARCHAR(16) NOT NULL,
    app_version VARCHAR(64),
    registered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    CONSTRAINT ck_driver_devices_platform CHECK (platform IN ('ANDROID', 'IOS')),
    CONSTRAINT uq_driver_devices_driver_id_id UNIQUE (driver_id, id)
);

CREATE INDEX idx_driver_devices_driver_active
    ON driver_devices (driver_id, registered_at DESC)
    WHERE revoked_at IS NULL;

CREATE TABLE driver_availability_sessions (
    id UUID PRIMARY KEY,
    driver_id UUID NOT NULL,
    device_id UUID NOT NULL,
    status VARCHAR(16) NOT NULL,
    consent_version VARCHAR(64) NOT NULL,
    permission_status VARCHAR(32) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    last_heartbeat_at TIMESTAMPTZ NOT NULL,
    lease_expires_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ,
    end_reason VARCHAR(32),
    offline_upload_grace_until TIMESTAMPTZ,
    last_accepted_sequence BIGINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_driver_sessions_status CHECK (status IN ('ACTIVE', 'ENDED', 'REVOKED', 'EXPIRED')),
    CONSTRAINT ck_driver_sessions_permission CHECK (
        permission_status IN ('WHEN_IN_USE', 'ALWAYS', 'FOREGROUND_ONLY', 'DENIED', 'RESTRICTED')
    ),
    CONSTRAINT ck_driver_sessions_sequence CHECK (last_accepted_sequence >= 0),
    CONSTRAINT ck_driver_sessions_version CHECK (version >= 0),
    CONSTRAINT ck_driver_sessions_heartbeat CHECK (last_heartbeat_at >= started_at),
    CONSTRAINT ck_driver_sessions_consent CHECK (length(trim(consent_version)) > 0),
    CONSTRAINT ck_driver_sessions_lifecycle CHECK (
        (status = 'ACTIVE' AND ended_at IS NULL AND end_reason IS NULL)
        OR (status <> 'ACTIVE' AND ended_at IS NOT NULL AND end_reason IS NOT NULL)
    ),
    CONSTRAINT ck_driver_sessions_lease CHECK (lease_expires_at >= last_heartbeat_at),
    CONSTRAINT fk_driver_sessions_device
        FOREIGN KEY (driver_id, device_id) REFERENCES driver_devices (driver_id, id),
    CONSTRAINT uq_driver_sessions_owner UNIQUE (id, driver_id, device_id)
);

CREATE UNIQUE INDEX uq_driver_sessions_one_active_per_driver
    ON driver_availability_sessions (driver_id)
    WHERE status = 'ACTIVE';

CREATE INDEX idx_driver_sessions_expired_lease
    ON driver_availability_sessions (lease_expires_at)
    WHERE status = 'ACTIVE';

CREATE TABLE driver_location_batches (
    id UUID PRIMARY KEY,
    tracking_session_id UUID NOT NULL,
    driver_id UUID NOT NULL,
    device_id UUID NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    payload_sha256 CHAR(64) NOT NULL,
    accepted_count INTEGER NOT NULL,
    duplicate_count INTEGER NOT NULL,
    acknowledged_through_sequence BIGINT NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_location_batches_counts CHECK (
        accepted_count >= 0 AND duplicate_count >= 0
    ),
    CONSTRAINT ck_location_batches_ack CHECK (acknowledged_through_sequence >= 0),
    CONSTRAINT ck_location_batches_idempotency_key CHECK (length(trim(idempotency_key)) > 0),
    CONSTRAINT ck_location_batches_hash CHECK (length(payload_sha256) = 64 AND payload_sha256 ~ '^[0-9a-f]{64}),
    CONSTRAINT uq_location_batches_idempotency UNIQUE (tracking_session_id, idempotency_key),
    CONSTRAINT uq_location_batches_owner UNIQUE (id, tracking_session_id, driver_id, device_id),
    CONSTRAINT fk_location_batches_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id)
);

CREATE TABLE driver_location_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tracking_session_id UUID NOT NULL,
    driver_id UUID NOT NULL,
    device_id UUID NOT NULL,
    sequence BIGINT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    accuracy_meters REAL,
    speed_meters_per_second REAL,
    heading_degrees REAL,
    recorded_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    batch_id UUID NOT NULL,
    CONSTRAINT ck_location_history_sequence CHECK (sequence > 0),
    CONSTRAINT ck_location_history_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_location_history_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_location_history_accuracy CHECK (accuracy_meters IS NULL OR accuracy_meters >= 0 AND accuracy_meters < 'Infinity'::real),
    CONSTRAINT ck_location_history_speed CHECK (speed_meters_per_second IS NULL OR speed_meters_per_second >= 0 AND speed_meters_per_second < 'Infinity'::real),
    CONSTRAINT ck_location_history_heading CHECK (heading_degrees IS NULL OR heading_degrees >= 0 AND heading_degrees < 360),
    CONSTRAINT uq_location_history_session_sequence UNIQUE (tracking_session_id, sequence),
    CONSTRAINT fk_location_history_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id),
    CONSTRAINT fk_location_history_batch
        FOREIGN KEY (batch_id, tracking_session_id, driver_id, device_id)
        REFERENCES driver_location_batches (id, tracking_session_id, driver_id, device_id)
);

CREATE INDEX idx_location_history_location_gist
    ON driver_location_history USING GIST (location);

CREATE INDEX idx_location_history_session_recorded
    ON driver_location_history (tracking_session_id, recorded_at DESC);

CREATE INDEX idx_location_history_driver_recorded
    ON driver_location_history (driver_id, recorded_at DESC);

CREATE TABLE driver_latest_locations (
    driver_id UUID PRIMARY KEY,
    tracking_session_id UUID NOT NULL,
    device_id UUID NOT NULL,
    sequence BIGINT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    accuracy_meters REAL,
    speed_meters_per_second REAL,
    heading_degrees REAL,
    recorded_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_latest_location_sequence CHECK (sequence > 0),
    CONSTRAINT ck_latest_location_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_latest_location_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_latest_location_accuracy CHECK (accuracy_meters IS NULL OR accuracy_meters >= 0 AND accuracy_meters < 'Infinity'::real),
    CONSTRAINT ck_latest_location_speed CHECK (speed_meters_per_second IS NULL OR speed_meters_per_second >= 0 AND speed_meters_per_second < 'Infinity'::real),
    CONSTRAINT ck_latest_location_heading CHECK (heading_degrees IS NULL OR heading_degrees >= 0 AND heading_degrees < 360),
    CONSTRAINT fk_latest_location_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id)
);

CREATE INDEX idx_latest_locations_location_gist
    ON driver_latest_locations USING GIST (location);

CREATE INDEX idx_latest_locations_freshness
    ON driver_latest_locations (received_at DESC);
),
    CONSTRAINT uq_location_batches_idempotency UNIQUE (tracking_session_id, idempotency_key),
    CONSTRAINT uq_location_batches_owner UNIQUE (id, tracking_session_id, driver_id, device_id),
    CONSTRAINT fk_location_batches_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id)
);

CREATE TABLE driver_location_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tracking_session_id UUID NOT NULL,
    driver_id UUID NOT NULL,
    device_id UUID NOT NULL,
    sequence BIGINT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    accuracy_meters REAL,
    speed_meters_per_second REAL,
    heading_degrees REAL,
    recorded_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    batch_id UUID NOT NULL,
    CONSTRAINT ck_location_history_sequence CHECK (sequence > 0),
    CONSTRAINT ck_location_history_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_location_history_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_location_history_accuracy CHECK (accuracy_meters IS NULL OR accuracy_meters >= 0 AND accuracy_meters < 'Infinity'::real),
    CONSTRAINT ck_location_history_speed CHECK (speed_meters_per_second IS NULL OR speed_meters_per_second >= 0 AND speed_meters_per_second < 'Infinity'::real),
    CONSTRAINT ck_location_history_heading CHECK (heading_degrees IS NULL OR heading_degrees >= 0 AND heading_degrees < 360),
    CONSTRAINT uq_location_history_session_sequence UNIQUE (tracking_session_id, sequence),
    CONSTRAINT fk_location_history_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id),
    CONSTRAINT fk_location_history_batch
        FOREIGN KEY (batch_id, tracking_session_id, driver_id, device_id)
        REFERENCES driver_location_batches (id, tracking_session_id, driver_id, device_id)
);

CREATE INDEX idx_location_history_location_gist
    ON driver_location_history USING GIST (location);

CREATE INDEX idx_location_history_session_recorded
    ON driver_location_history (tracking_session_id, recorded_at DESC);

CREATE INDEX idx_location_history_driver_recorded
    ON driver_location_history (driver_id, recorded_at DESC);

CREATE TABLE driver_latest_locations (
    driver_id UUID PRIMARY KEY,
    tracking_session_id UUID NOT NULL,
    device_id UUID NOT NULL,
    sequence BIGINT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    accuracy_meters REAL,
    speed_meters_per_second REAL,
    heading_degrees REAL,
    recorded_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_latest_location_sequence CHECK (sequence > 0),
    CONSTRAINT ck_latest_location_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_latest_location_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_latest_location_accuracy CHECK (accuracy_meters IS NULL OR accuracy_meters >= 0 AND accuracy_meters < 'Infinity'::real),
    CONSTRAINT ck_latest_location_speed CHECK (speed_meters_per_second IS NULL OR speed_meters_per_second >= 0 AND speed_meters_per_second < 'Infinity'::real),
    CONSTRAINT ck_latest_location_heading CHECK (heading_degrees IS NULL OR heading_degrees >= 0 AND heading_degrees < 360),
    CONSTRAINT fk_latest_location_session
        FOREIGN KEY (tracking_session_id, driver_id, device_id)
        REFERENCES driver_availability_sessions (id, driver_id, device_id)
);

CREATE INDEX idx_latest_locations_location_gist
    ON driver_latest_locations USING GIST (location);

CREATE INDEX idx_latest_locations_freshness
    ON driver_latest_locations (received_at DESC);
