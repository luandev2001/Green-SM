package com.greensm.platform;

import java.time.Duration;
import java.util.UUID;

import com.greensm.platform.driver.persistence.DriverAvailabilitySessionRepository;
import com.greensm.platform.driver.persistence.DriverAvailabilitySessionRepository.DriverAvailabilitySession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DriverAvailabilitySessionRepositoryTests {

    @Autowired
    private DriverAvailabilitySessionRepository sessions;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createsHeartbeatsAndEndsSessionWithBoundedOfflineGrace() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        sessions.registerDevice(driverId, deviceId, "ANDROID", "test-build");
        DriverAvailabilitySession created = sessions.createActiveSession(
                sessionId, driverId, deviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(60));

        assertThat(created.status()).isEqualTo("ACTIVE");
        assertThat(created.version()).isZero();
        assertThat(sessions.heartbeat(
                sessionId, driverId, deviceId, 0, Duration.ofSeconds(60))).isTrue();
        assertThat(sessions.heartbeat(
                sessionId, driverId, deviceId, 0, Duration.ofSeconds(60))).isFalse();
        assertThat(sessions.findById(sessionId)).get()
                .extracting(DriverAvailabilitySession::version).isEqualTo(1L);

        assertThat(sessions.endSession(
                sessionId, driverId, deviceId, "DRIVER_OFFLINE", Duration.ofMinutes(5))).isTrue();

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM driver_availability_sessions WHERE id = ?",
                String.class,
                sessionId);
        Boolean hasGrace = jdbcTemplate.queryForObject(
                "SELECT offline_upload_grace_until IS NOT NULL FROM driver_availability_sessions WHERE id = ?",
                Boolean.class,
                sessionId);

        assertThat(status).isEqualTo("ENDED");
        assertThat(hasGrace).isTrue();
    }

    @Test
    void databasePreventsTwoActiveSessionsForOneDriver() {
        UUID driverId = UUID.randomUUID();
        UUID firstDeviceId = UUID.randomUUID();
        UUID secondDeviceId = UUID.randomUUID();

        sessions.registerDevice(driverId, firstDeviceId, "ANDROID", "test-build");
        sessions.registerDevice(driverId, secondDeviceId, "IOS", "test-build");
        sessions.createActiveSession(
                UUID.randomUUID(), driverId, firstDeviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(60));

        assertThatThrownBy(() -> sessions.createActiveSession(
                UUID.randomUUID(), driverId, secondDeviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(60)))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void revokedSessionDoesNotReceiveOfflineUploadGrace() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        sessions.registerDevice(driverId, deviceId, "IOS", "test-build");
        sessions.createActiveSession(
                sessionId, driverId, deviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(60));

        assertThat(sessions.endSession(
                sessionId, driverId, deviceId, "SESSION_REVOKED", Duration.ZERO)).isTrue();

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM driver_availability_sessions WHERE id = ?",
                String.class,
                sessionId);
        Boolean hasGrace = jdbcTemplate.queryForObject(
                "SELECT offline_upload_grace_until IS NOT NULL FROM driver_availability_sessions WHERE id = ?",
                Boolean.class,
                sessionId);

        assertThat(status).isEqualTo("REVOKED");
        assertThat(hasGrace).isFalse();
    }

    @Test
    void doesNotAllowDevicePlatformIdentityToChange() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();

        sessions.registerDevice(driverId, deviceId, "ANDROID", "test-build");

        assertThatThrownBy(() -> sessions.registerDevice(driverId, deviceId, "IOS", "test-build"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void requiresBackgroundLocationPermissionForOnlineSession() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();

        sessions.registerDevice(driverId, deviceId, "ANDROID", "test-build");

        assertThatThrownBy(() -> sessions.createActiveSession(
                UUID.randomUUID(), driverId, deviceId, "consent-v1", "WHEN_IN_USE", Duration.ofSeconds(60)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotCreateSessionForRevokedDevice() {
        UUID driverId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();

        sessions.registerDevice(driverId, deviceId, "ANDROID", "test-build");
        jdbcTemplate.update(
                "UPDATE driver_devices SET revoked_at = CURRENT_TIMESTAMP WHERE driver_id = ? AND id = ?",
                driverId,
                deviceId);

        assertThatThrownBy(() -> sessions.createActiveSession(
                UUID.randomUUID(), driverId, deviceId, "consent-v1", "ALWAYS", Duration.ofSeconds(60)))
                .isInstanceOf(IllegalStateException.class);
    }
}
