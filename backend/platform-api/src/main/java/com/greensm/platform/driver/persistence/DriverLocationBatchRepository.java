package com.greensm.platform.driver.persistence;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.sql.Timestamp;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transactional, idempotent persistence for driver location batches.
 *
 * Caller must supply driver identity from the authenticated server-side principal.
 * This repository does not expose a client-controlled driver ownership boundary.
 */
@Repository
public class DriverLocationBatchRepository {

    private static final int MAX_BATCH_SIZE = 500;
    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 128;
    private static final double MAX_ACCURACY_METERS = 100_000;

    private final NamedParameterJdbcTemplate jdbc;

    public DriverLocationBatchRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Persists a complete batch atomically. Sequence numbers must be contiguous for
     * newly accepted samples; previously accepted sequence numbers are acknowledged
     * as duplicates. A sequence gap rejects the whole transaction.
     */
    @Transactional
    public BatchAcknowledgement ingest(
            UUID batchId,
            UUID sessionId,
            UUID driverId,
            UUID deviceId,
            String idempotencyKey,
            List<LocationSample> samples
    ) {
        Objects.requireNonNull(batchId, "batchId");
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(driverId, "driverId");
        Objects.requireNonNull(deviceId, "deviceId");
        validateBatchMetadata(idempotencyKey, samples);
        String payloadSha256 = calculatePayloadSha256(samples);

        Map<String, Object> session = jdbc.queryForMap("""
                SELECT status, end_reason, lease_expires_at, offline_upload_grace_until,
                       last_accepted_sequence, started_at, ended_at
                FROM driver_availability_sessions
                WHERE id = :sessionId
                  AND driver_id = :driverId
                  AND device_id = :deviceId
                FOR UPDATE
                """, Map.of(
                "sessionId", sessionId,
                "driverId", driverId,
                "deviceId", deviceId));

        List<BatchAcknowledgement> previous = jdbc.query("""
                SELECT id, accepted_count, duplicate_count, acknowledged_through_sequence, payload_sha256
                FROM driver_location_batches
                WHERE tracking_session_id = :sessionId
                  AND idempotency_key = :idempotencyKey
                """, Map.of("sessionId", sessionId, "idempotencyKey", idempotencyKey),
                (rs, rowNum) -> {
                    String previousHash = rs.getString("payload_sha256").trim();
                    if (!previousHash.equals(payloadSha256)) {
                        throw new IdempotencyConflictException(
                                "Idempotency key was already used with a different payload");
                    }
                    return new BatchAcknowledgement(
                            rs.getObject("id", UUID.class),
                            rs.getInt("accepted_count"),
                            rs.getInt("duplicate_count"),
                            rs.getLong("acknowledged_through_sequence"),
                            true);
                });
        if (!previous.isEmpty()) {
            return previous.getFirst();
        }

        String status = (String) session.get("status");
        Instant now = toInstant(jdbc.queryForObject("SELECT CURRENT_TIMESTAMP", Map.of(), Object.class));
        Instant leaseExpiresAt = toInstant(session.get("lease_expires_at"));
        boolean activeAndLeased = "ACTIVE".equals(status) && leaseExpiresAt.isAfter(now);
        boolean offlineGrace = "ENDED".equals(status)
                && "DRIVER_OFFLINE".equals(session.get("end_reason"))
                && session.get("offline_upload_grace_until") != null
                && toInstant(session.get("offline_upload_grace_until")).isAfter(now);
        if (!activeAndLeased && !offlineGrace) {
            throw new SessionNotAcceptingLocationsException("Tracking session is not authorized to accept locations");
        }

        long lastAcceptedSequence = ((Number) session.get("last_accepted_sequence")).longValue();
        int accepted = 0;
        int duplicates = 0;
        Set<Long> batchSequences = new HashSet<>();
        long previousBatchSequence = 0;
        Instant sessionStartedAt = toInstant(session.get("started_at"));
        Instant sessionEndedAt = session.get("ended_at") == null ? null : toInstant(session.get("ended_at"));
        for (LocationSample sample : samples) {
            validateSample(sample);
            if (sample.recordedAt().isBefore(sessionStartedAt)
                    || sample.recordedAt().isBefore(now.minusSeconds(900))
                    || sample.recordedAt().isAfter(now.plusSeconds(120))
                    || (sessionEndedAt != null && sample.recordedAt().isAfter(sessionEndedAt))) {
                throw new InvalidLocationBatchException("Location sample timestamp is outside the authorized session window");
            }
            if (!batchSequences.add(sample.sequence())) {
                throw new InvalidLocationBatchException("A batch cannot contain duplicate sequence numbers");
            }
            if (sample.sequence() <= previousBatchSequence) {
                throw new InvalidLocationBatchException("Samples must be ordered by strictly increasing sequence");
            }
            previousBatchSequence = sample.sequence();
        }

        jdbc.update("""
                INSERT INTO driver_location_batches (
                    id, tracking_session_id, driver_id, device_id, idempotency_key, payload_sha256,
                    accepted_count, duplicate_count, acknowledged_through_sequence
                ) VALUES (
                    :batchId, :sessionId, :driverId, :deviceId, :idempotencyKey, :payloadSha256,
                    0, 0, :initialSequence
                )
                """, new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("sessionId", sessionId)
                .addValue("driverId", driverId)
                .addValue("deviceId", deviceId)
                .addValue("idempotencyKey", idempotencyKey)
                .addValue("payloadSha256", payloadSha256)
                .addValue("initialSequence", lastAcceptedSequence));

        for (LocationSample sample : samples) {
            if (sample.sequence() <= lastAcceptedSequence) {
                if (!matchesPreviouslyAcceptedSample(sessionId, sample)) {
                    throw new IdempotencyConflictException(
                            "A previously accepted sequence was retried with different location data");
                }
                duplicates++;
                continue;
            }
            jdbc.update("""
                    INSERT INTO driver_location_history (
                        tracking_session_id, driver_id, device_id, sequence,
                        latitude, longitude, location, accuracy_meters,
                        speed_meters_per_second, heading_degrees, recorded_at, batch_id
                    ) VALUES (
                        :sessionId, :driverId, :deviceId, :sequence,
                        :latitude, :longitude,
                        ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                        :accuracy, :speed, :heading, :recordedAt, :batchId
                    )
                    """, sampleParameters(sample)
                    .addValue("sessionId", sessionId)
                    .addValue("driverId", driverId)
                    .addValue("deviceId", deviceId)
                    .addValue("batchId", batchId));

            jdbc.update("""
                    INSERT INTO driver_latest_locations (
                        driver_id, tracking_session_id, device_id, sequence,
                        latitude, longitude, location, accuracy_meters,
                        speed_meters_per_second, heading_degrees, recorded_at, received_at
                    )
                    SELECT :driverId, :sessionId, :deviceId, :sequence,
                           :latitude, :longitude,
                           ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                           :accuracy, :speed, :heading, :recordedAt, CURRENT_TIMESTAMP
                    ON CONFLICT (driver_id) DO UPDATE
                    SET tracking_session_id = EXCLUDED.tracking_session_id,
                        device_id = EXCLUDED.device_id,
                        sequence = EXCLUDED.sequence,
                        latitude = EXCLUDED.latitude,
                        longitude = EXCLUDED.longitude,
                        location = EXCLUDED.location,
                        accuracy_meters = EXCLUDED.accuracy_meters,
                        speed_meters_per_second = EXCLUDED.speed_meters_per_second,
                        heading_degrees = EXCLUDED.heading_degrees,
                        recorded_at = EXCLUDED.recorded_at,
                        received_at = CURRENT_TIMESTAMP
                    WHERE driver_latest_locations.tracking_session_id = EXCLUDED.tracking_session_id
                       OR EXISTS (
                           SELECT 1
                           FROM driver_availability_sessions incoming_session
                           JOIN driver_availability_sessions current_session
                             ON current_session.id = driver_latest_locations.tracking_session_id
                           WHERE incoming_session.id = EXCLUDED.tracking_session_id
                             AND current_session.started_at < incoming_session.started_at
                       )
                    """, sampleParameters(sample)
                    .addValue("driverId", driverId)
                    .addValue("sessionId", sessionId)
                    .addValue("deviceId", deviceId));

            lastAcceptedSequence = sample.sequence();
            accepted++;
        }

        jdbc.update("""
                UPDATE driver_availability_sessions
                SET last_accepted_sequence = :lastSequence,
                    updated_at = CURRENT_TIMESTAMP,
                    version = version + 1
                WHERE id = :sessionId
                """, Map.of("lastSequence", lastAcceptedSequence, "sessionId", sessionId));

        jdbc.update("""
                UPDATE driver_location_batches
                SET accepted_count = :accepted,
                    duplicate_count = :duplicates,
                    acknowledged_through_sequence = :lastSequence
                WHERE id = :batchId
                """, Map.of(
                "accepted", accepted,
                "duplicates", duplicates,
                "lastSequence", lastAcceptedSequence,
                "batchId", batchId));

        return new BatchAcknowledgement(batchId, accepted, duplicates, lastAcceptedSequence, false);
    }

    private boolean matchesPreviouslyAcceptedSample(UUID sessionId, LocationSample sample) {
        List<Boolean> matches = jdbc.query("""
                SELECT latitude, longitude, accuracy_meters, speed_meters_per_second,
                       heading_degrees, recorded_at
                FROM driver_location_history
                WHERE tracking_session_id = :sessionId
                  AND sequence = :sequence
                """, Map.of("sessionId", sessionId, "sequence", sample.sequence()), (rs, rowNum) ->
                Double.compare(rs.getDouble("latitude"), sample.latitude()) == 0
                        && Double.compare(rs.getDouble("longitude"), sample.longitude()) == 0
                        && Objects.equals((Float) rs.getObject("accuracy_meters"), sample.accuracyMeters())
                        && Objects.equals((Float) rs.getObject("speed_meters_per_second"), sample.speedMetersPerSecond())
                        && Objects.equals((Float) rs.getObject("heading_degrees"), sample.headingDegrees())
                        && toInstant(rs.getObject("recorded_at")).equals(sample.recordedAt().truncatedTo(ChronoUnit.MICROS)));
        return !matches.isEmpty() && matches.getFirst();
    }

    private static Instant toInstant(Object value) {
        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toInstant();
        }
        if (value instanceof java.time.OffsetDateTime offsetDateTime) {
            return offsetDateTime.toInstant();
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        throw new IllegalStateException("Unsupported database timestamp type: " + value);
    }

    private static MapSqlParameterSource sampleParameters(LocationSample sample) {
        return new MapSqlParameterSource()
                .addValue("sequence", sample.sequence())
                .addValue("latitude", sample.latitude())
                .addValue("longitude", sample.longitude())
                .addValue("accuracy", sample.accuracyMeters())
                .addValue("speed", sample.speedMetersPerSecond())
                .addValue("heading", sample.headingDegrees())
                .addValue("recordedAt", Timestamp.from(sample.recordedAt().truncatedTo(ChronoUnit.MICROS)));
    }

    private static String calculatePayloadSha256(List<LocationSample> samples) {
        StringBuilder canonical = new StringBuilder();
        for (LocationSample sample : samples) {
            validateSample(sample);
            canonical.append(sample.sequence()).append('|')
                    .append(Double.toHexString(sample.latitude())).append('|')
                    .append(Double.toHexString(sample.longitude())).append('|')
                    .append(sample.accuracyMeters() == null ? "-" : Float.toHexString(sample.accuracyMeters())).append('|')
                    .append(sample.speedMetersPerSecond() == null ? "-" : Float.toHexString(sample.speedMetersPerSecond())).append('|')
                    .append(sample.headingDegrees() == null ? "-" : Float.toHexString(sample.headingDegrees())).append('|')
                    .append(sample.recordedAt().truncatedTo(ChronoUnit.MICROS)).append('\n');
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available in the Java runtime", exception);
        }
    }

    private static void validateBatchMetadata(
            String idempotencyKey,
            List<LocationSample> samples
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > MAX_IDEMPOTENCY_KEY_LENGTH) {
            throw new InvalidLocationBatchException("Idempotency key must contain 1 to 128 characters");
        }
        if (samples == null || samples.isEmpty() || samples.size() > MAX_BATCH_SIZE) {
            throw new InvalidLocationBatchException("Batch size must be between 1 and 500 samples");
        }
    }

    private static void validateSample(LocationSample sample) {
        if (sample == null || sample.sequence() < 1 || sample.recordedAt() == null) {
            throw new InvalidLocationBatchException("Location sample is missing required fields");
        }
        if (!Double.isFinite(sample.latitude()) || sample.latitude() < -90 || sample.latitude() > 90
                || !Double.isFinite(sample.longitude()) || sample.longitude() < -180 || sample.longitude() > 180) {
            throw new InvalidLocationBatchException("Location coordinates are outside valid ranges");
        }
        if (sample.accuracyMeters() != null
                && (!Float.isFinite(sample.accuracyMeters()) || sample.accuracyMeters() < 0
                || sample.accuracyMeters() > MAX_ACCURACY_METERS)) {
            throw new InvalidLocationBatchException("Location accuracy is invalid");
        }
        if (sample.speedMetersPerSecond() != null
                && (!Float.isFinite(sample.speedMetersPerSecond()) || sample.speedMetersPerSecond() < 0)) {
            throw new InvalidLocationBatchException("Location speed is invalid");
        }
        if (sample.headingDegrees() != null
                && (!Float.isFinite(sample.headingDegrees()) || sample.headingDegrees() < 0
                || sample.headingDegrees() >= 360)) {
            throw new InvalidLocationBatchException("Location heading must be in [0, 360)");
        }
    }

    public record LocationSample(
            long sequence,
            double latitude,
            double longitude,
            Float accuracyMeters,
            Float speedMetersPerSecond,
            Float headingDegrees,
            Instant recordedAt
    ) {
    }

    public record BatchAcknowledgement(
            UUID batchId,
            int acceptedCount,
            int duplicateCount,
            long acknowledgedThroughSequence,
            boolean replayed
    ) {
    }

    public static class InvalidLocationBatchException extends RuntimeException {
        public InvalidLocationBatchException(String message) {
            super(message);
        }
    }

    public static class IdempotencyConflictException extends RuntimeException {
        public IdempotencyConflictException(String message) {
            super(message);
        }
    }

    public static class SessionNotAcceptingLocationsException extends RuntimeException {
        public SessionNotAcceptingLocationsException(String message) {
            super(message);
        }
    }
}
