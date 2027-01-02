package com.greensm.platform;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.greensm.platform.driver.persistence.DriverAvailabilitySessionRepository;
import com.greensm.platform.driver.persistence.DriverLocationBatchRepository;
import com.greensm.platform.driver.persistence.DriverLocationBatchRepository.BatchAcknowledgement;
import com.greensm.platform.driver.persistence.DriverLocationBatchRepository.LocationSample;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DriverLocationBatchRepositoryTests {


    @Autowired
    private DriverAvailabilitySessionRepository sessions;

    @Autowired
    private DriverLocationBatchRepository batches;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void persistsHistoryAndLatestLocationAndAcknowledgesBatchReplay() {
        Fixture fixture = createFixture();
        List<LocationSample> samples = List.of(sample(1, 10.75, 106.65), sample(2, 10.76, 106.66));

        BatchAcknowledgement accepted = batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "batch-001", samples);

        assertThat(accepted.acceptedCount()).isEqualTo(2);
        assertThat(accepted.duplicateCount()).isZero();
        assertThat(accepted.acknowledgedThroughSequence()).isEqualTo(2);
        assertThat(accepted.replayed()).isFalse();

        Integer historyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM driver_location_history WHERE tracking_session_id = ?",
                Integer.class, fixture.sessionId());
        Long latestSequence = jdbcTemplate.queryForObject(
                "SELECT sequence FROM driver_latest_locations WHERE driver_id = ?",
                Long.class, fixture.driverId());
        String batchId = jdbcTemplate.queryForObject(
                "SELECT id::text FROM driver_location_batches WHERE tracking_session_id = ? AND idempotency_key = ?",
                String.class, fixture.sessionId(), "batch-001");

        assertThat(historyCount).isEqualTo(2);
        assertThat(latestSequence).isEqualTo(2L);
        assertThat(batchId).isEqualTo(accepted.batchId().toString());

        assertThat(sessions.endSession(
                fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "SESSION_REVOKED", Duration.ZERO)).isTrue();

        BatchAcknowledgement replay = batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "batch-001", samples);
        assertThat(replay).isEqualTo(new BatchAcknowledgement(
                accepted.batchId(), 2, 0, 2, true));
    }

    @Test
    void rejectsIdempotencyKeyReuseWithDifferentCanonicalPayload() {
        Fixture fixture = createFixture();
        List<LocationSample> samples = List.of(sample(1, 10.75, 106.65));

        batches.ingest(UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "same-key", samples);

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "same-key", List.of(sample(1, 10.751, 106.65))))
                .isInstanceOf(DriverLocationBatchRepository.IdempotencyConflictException.class);
    }

    @Test
    void acknowledgesPreviouslyAcceptedSequencesWithoutDuplicatingHistory() {
        Fixture fixture = createFixture();
        LocationSample firstSample = sample(1, 10.75, 106.65);
        batches.ingest(UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "first-batch", List.of(firstSample));

        BatchAcknowledgement duplicate = batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "retry-with-new-key",
                List.of(firstSample, sample(2, 10.76, 106.66)));

        assertThat(duplicate.acceptedCount()).isEqualTo(1);
        assertThat(duplicate.duplicateCount()).isEqualTo(1);
        assertThat(duplicate.acknowledgedThroughSequence()).isEqualTo(2);
        Integer historyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM driver_location_history WHERE tracking_session_id = ?",
                Integer.class, fixture.sessionId());
        assertThat(historyCount).isEqualTo(2);
    }

    @Test
    void rejectsChangedPayloadForPreviouslyAcceptedSequence() {
        Fixture fixture = createFixture();
        batches.ingest(UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "original-batch", List.of(sample(1, 10.75, 106.65)));

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "mutated-retry", List.of(sample(1, 10.751, 106.65))))
                .isInstanceOf(DriverLocationBatchRepository.IdempotencyConflictException.class);
    }

    @Test
    void acceptsMonotonicSequenceGapAfterLocalQueueRetention() {
        Fixture fixture = createFixture();

        BatchAcknowledgement accepted = batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "retention-gap-batch", List.of(sample(5, 10.76, 106.66)));

        assertThat(accepted.acceptedCount()).isEqualTo(1);
        assertThat(accepted.acknowledgedThroughSequence()).isEqualTo(5);
        Integer historyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM driver_location_history WHERE tracking_session_id = ?",
                Integer.class, fixture.sessionId());
        assertThat(historyCount).isEqualTo(1);
    }

    @Test
    void rejectsOutOfOrderSamplesWithinBatch() {
        Fixture fixture = createFixture();

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "out-of-order", List.of(sample(2, 10.76, 106.66), sample(1, 10.75, 106.65))))
                .isInstanceOf(DriverLocationBatchRepository.InvalidLocationBatchException.class);

        Integer batchCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM driver_location_batches WHERE tracking_session_id = ?",
                Integer.class, fixture.sessionId());
        assertThat(batchCount).isZero();
    }

    @Test
    void acceptsDelayedUploadsOnlyDuringOfflineGrace() {
        Fixture fixture = createFixture();
        LocationSample capturedBeforeOffline = sample(1, 10.75, 106.65);
        assertThat(sessions.endSession(
                fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "DRIVER_OFFLINE", Duration.ofMinutes(5))).isTrue();

        BatchAcknowledgement accepted = batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "offline-upload", List.of(capturedBeforeOffline));

        assertThat(accepted.acceptedCount()).isEqualTo(1);
    }

    @Test
    void rejectsSamplesRecordedAfterOfflineTransition() {
        Fixture fixture = createFixture();
        assertThat(sessions.endSession(
                fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "DRIVER_OFFLINE", Duration.ofMinutes(5))).isTrue();

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "after-offline", List.of(sample(1, 10.75, 106.65))))
                .isInstanceOf(DriverLocationBatchRepository.InvalidLocationBatchException.class);
    }

    @Test
    void rejectsSamplesOlderThanLocalRetentionWindow() {
        Fixture fixture = createFixture();
        LocationSample stale = new LocationSample(
                1, 10.75, 106.65, 5.0f, 2.5f, 90.0f, Instant.now().minus(Duration.ofMinutes(16)));

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "stale-location", List.of(stale)))
                .isInstanceOf(DriverLocationBatchRepository.InvalidLocationBatchException.class);
    }

    @Test
    void rejectsRevokedSessionForNewBatch() {
        Fixture fixture = createFixture();
        sessions.endSession(
                fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "SESSION_REVOKED", Duration.ZERO);

        assertThatThrownBy(() -> batches.ingest(
                UUID.randomUUID(), fixture.sessionId(), fixture.driverId(), fixture.deviceId(),
                "revoked-upload", List.of(sample(1, 10.75, 106.65))))
                .isInstanceOf(DriverLocationBatchRepository.SessionNotAcceptingLocationsException.class);
    }

    private Fixture createFixture() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        sessions.registerDevice(driverId, deviceId, "ANDROID", "test-build");
        sessions.createActiveSession(
                sessionId, driverId, deviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(120));
        return new Fixture(driverId, deviceId, sessionId);
    }

    private static LocationSample sample(long sequence, double latitude, double longitude) {
        return new LocationSample(
                sequence, latitude, longitude, 5.0f, 2.5f, 90.0f,
                Instant.now());
    }

    private record Fixture(UUID driverId, UUID deviceId, UUID sessionId) {
    }
}
