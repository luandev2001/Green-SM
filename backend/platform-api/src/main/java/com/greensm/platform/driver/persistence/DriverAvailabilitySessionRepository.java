package com.greensm.platform.driver.persistence;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persistence boundary for driver device registration and availability sessions.
 *
 * The driver ID must come from a trusted server-side identity context. This class
 * deliberately does not accept driver identity from an untrusted request payload.
 */
@Repository
public class DriverAvailabilitySessionRepository {

    private static final long MAX_LEASE_SECONDS = 300;
    private static final long MAX_OFFLINE_GRACE_SECONDS = 900;

    private static final RowMapper<DriverAvailabilitySession> SESSION_ROW_MAPPER = (rs, rowNum) ->
            new DriverAvailabilitySession(
                    rs.getObject("id", UUID.class),
                    rs.getObject("driver_id", UUID.class),
                    rs.getObject("device_id", UUID.class),
                    rs.getString("status"),
                    rs.getTimestamp("started_at").toInstant(),
                    rs.getTimestamp("last_heartbeat_at").toInstant(),
                    rs.getTimestamp("lease_expires_at").toInstant(),
                    rs.getLong("version")
            );

    private final NamedParameterJdbcTemplate jdbc;

    public DriverAvailabilitySessionRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Registers a device if it is new, or refreshes metadata for a non-revoked device.
     * A revoked device cannot be silently reactivated by this operation.
     */
    @Transactional
    public void registerDevice(
            UUID driverId,
            UUID deviceId,
            String platform,
            String appVersion
    ) {
        Objects.requireNonNull(driverId, "driverId");
        Objects.requireNonNull(deviceId, "deviceId");
        requireOneOf(platform, "platform", "ANDROID", "IOS");

        int changed = jdbc.update("""
                INSERT INTO driver_devices (
                    id, driver_id, platform, app_version, registered_at, last_seen_at
                ) VALUES (
                    :deviceId, :driverId, :platform, :appVersion, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
                )
                ON CONFLICT (driver_id, id) DO UPDATE
                SET app_version = EXCLUDED.app_version,
                    last_seen_at = CURRENT_TIMESTAMP
                WHERE driver_devices.platform = EXCLUDED.platform
                  AND driver_devices.revoked_at IS NULL
                """, new MapSqlParameterSource()
                .addValue("deviceId", deviceId)
                .addValue("driverId", driverId)
                .addValue("platform", platform)
                .addValue("appVersion", appVersion));

        if (changed != 1) {
            throw new IllegalStateException("The device is revoked and cannot be reactivated implicitly");
        }
    }

    /**
     * Creates a server-owned availability session. The partial unique index is the
     * final concurrency guard against multiple ACTIVE sessions for one driver.
     */
    @Transactional
    public DriverAvailabilitySession createActiveSession(
            UUID sessionId,
            UUID driverId,
            UUID deviceId,
            String consentVersion,
            String permissionStatus,
            Duration leaseDuration
    ) {
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(driverId, "driverId");
        Objects.requireNonNull(deviceId, "deviceId");
        if (consentVersion == null || consentVersion.isBlank()) {
            throw new IllegalArgumentException("consentVersion must not be blank");
        }
        requireOneOf(permissionStatus, "permissionStatus", "ALWAYS");
        long leaseSeconds = boundedSeconds(leaseDuration, MAX_LEASE_SECONDS, "leaseDuration");

        int inserted = jdbc.update("""
                INSERT INTO driver_availability_sessions (
                    id, driver_id, device_id, status, consent_version, permission_status,
                    started_at, last_heartbeat_at, lease_expires_at
                )
                SELECT
                    :sessionId, :driverId, :deviceId, 'ACTIVE', :consentVersion, :permissionStatus,
                    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP + (:leaseSeconds * INTERVAL '1 second')
                FROM driver_devices
                WHERE driver_id = :driverId
                  AND id = :deviceId
                  AND revoked_at IS NULL
                """, new MapSqlParameterSource()
                .addValue("sessionId", sessionId)
                .addValue("driverId", driverId)
                .addValue("deviceId", deviceId)
                .addValue("consentVersion", consentVersion)
                .addValue("permissionStatus", permissionStatus)
                .addValue("leaseSeconds", leaseSeconds));

        if (inserted != 1) {
            throw new IllegalStateException("An active, non-revoked device registration is required");
        }

        return findById(sessionId).orElseThrow(
                () -> new IllegalStateException("Created availability session could not be read back"));
    }

    /**
     * Extends a live session lease using optimistic version checking.
     * Returns false for stale versions, expired sessions, or ownership mismatches.
     */
    @Transactional
    public boolean heartbeat(
            UUID sessionId,
            UUID driverId,
            UUID deviceId,
            long expectedVersion,
            Duration leaseDuration
    ) {
        long leaseSeconds = boundedSeconds(leaseDuration, MAX_LEASE_SECONDS, "leaseDuration");
        int changed = jdbc.update("""
                UPDATE driver_availability_sessions
                SET last_heartbeat_at = CURRENT_TIMESTAMP,
                    lease_expires_at = CURRENT_TIMESTAMP + (:leaseSeconds * INTERVAL '1 second'),
                    updated_at = CURRENT_TIMESTAMP,
                    version = version + 1
                WHERE id = :sessionId
                  AND driver_id = :driverId
                  AND device_id = :deviceId
                  AND status = 'ACTIVE'
                  AND lease_expires_at > CURRENT_TIMESTAMP
                  AND version = :expectedVersion
                """, new MapSqlParameterSource()
                .addValue("sessionId", sessionId)
                .addValue("driverId", driverId)
                .addValue("deviceId", deviceId)
                .addValue("expectedVersion", expectedVersion)
                .addValue("leaseSeconds", leaseSeconds));

        return changed == 1;
    }

    /**
     * Ends a session. Only normal driver-offline transitions receive a bounded
     * delayed-upload grace window; security revocations never receive one.
     */
    @Transactional
    public boolean endSession(
            UUID sessionId,
            UUID driverId,
            UUID deviceId,
            String endReason,
            Duration offlineUploadGrace
    ) {
        requireOneOf(endReason, "endReason",
                "DRIVER_OFFLINE", "SESSION_REVOKED", "PERMISSION_REVOKED", "ADMIN_REVOKED");
        long graceSeconds = endReason.equals("DRIVER_OFFLINE")
                ? boundedSeconds(offlineUploadGrace, MAX_OFFLINE_GRACE_SECONDS, "offlineUploadGrace")
                : 0;

        int changed = jdbc.update("""
                UPDATE driver_availability_sessions
                SET status = CASE
                        WHEN :endReason = 'DRIVER_OFFLINE' THEN 'ENDED'
                        ELSE 'REVOKED'
                    END,
                    ended_at = CURRENT_TIMESTAMP,
                    end_reason = :endReason,
                    offline_upload_grace_until = CASE
                        WHEN :endReason = 'DRIVER_OFFLINE'
                        THEN CURRENT_TIMESTAMP + (:graceSeconds * INTERVAL '1 second')
                        ELSE NULL
                    END,
                    updated_at = CURRENT_TIMESTAMP,
                    version = version + 1
                WHERE id = :sessionId
                  AND driver_id = :driverId
                  AND device_id = :deviceId
                  AND status = 'ACTIVE'
                """, new MapSqlParameterSource()
                .addValue("sessionId", sessionId)
                .addValue("driverId", driverId)
                .addValue("deviceId", deviceId)
                .addValue("endReason", endReason)
                .addValue("graceSeconds", graceSeconds));

        return changed == 1;
    }

    @Transactional(readOnly = true)
    public java.util.Optional<DriverAvailabilitySession> findById(UUID sessionId) {
        List<DriverAvailabilitySession> sessions = jdbc.query("""
                SELECT id, driver_id, device_id, status, started_at,
                       last_heartbeat_at, lease_expires_at, version
                FROM driver_availability_sessions
                WHERE id = :sessionId
                """, Map.of("sessionId", sessionId), SESSION_ROW_MAPPER);
        return sessions.stream().findFirst();
    }

    private static long boundedSeconds(Duration duration, long maximum, String fieldName) {
        Objects.requireNonNull(duration, fieldName);
        long seconds = duration.toSeconds();
        if (seconds < 1 || seconds > maximum || duration.toMillis() != seconds * 1000) {
            throw new IllegalArgumentException(
                    fieldName + " must be a whole number of seconds between 1 and " + maximum);
        }
        return seconds;
    }

    private static void requireOneOf(String value, String fieldName, String... allowed) {
        if (value == null || java.util.Arrays.stream(allowed).noneMatch(value::equals)) {
            throw new IllegalArgumentException(fieldName + " has an unsupported value");
        }
    }

    public record DriverAvailabilitySession(
            UUID id,
            UUID driverId,
            UUID deviceId,
            String status,
            Instant startedAt,
            Instant lastHeartbeatAt,
            Instant leaseExpiresAt,
            long version
    ) {
    }
}
