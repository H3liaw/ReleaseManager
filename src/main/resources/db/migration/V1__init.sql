-- V1: Initial schema for the Release Manager service.
-- Flyway runs this once on first startup and tracks it in the flyway_schema_history table.

CREATE TABLE IF NOT EXISTS services (
    id   BIGSERIAL    PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS system_versions (
    id             BIGSERIAL  PRIMARY KEY,
    version_number INTEGER    NOT NULL UNIQUE,
    created_at     TIMESTAMP  NOT NULL
);

CREATE TABLE IF NOT EXISTS service_version_snapshots (
    id                     BIGSERIAL PRIMARY KEY,
    system_version_id      BIGINT    NOT NULL REFERENCES system_versions(id),
    service_id             BIGINT    NOT NULL REFERENCES services(id),
    service_version_number INTEGER   NOT NULL,
    CONSTRAINT uq_snapshot_sysver_service UNIQUE (system_version_id, service_id)
);
