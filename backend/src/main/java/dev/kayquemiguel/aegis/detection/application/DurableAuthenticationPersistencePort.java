package dev.kayquemiguel.aegis.detection.application;

import dev.kayquemiguel.aegis.detection.AuthenticationDetectionAlert;
import dev.kayquemiguel.aegis.domain.event.AuthenticationEvent;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DurableAuthenticationPersistencePort {

    record ReplayEntry(AuthenticationEvent event, boolean processed) {
    }

    void acquireProcessingLock();

    boolean record(AuthenticationEvent event);

    Instant earliestPending();

    Optional<UUID> findProcessedAlertId(String sensorId, UUID eventId);

    List<ReplayEntry> findReplayEntriesSince(
            Instant fromInclusive,
            Instant afterIngestedAt,
            String afterSensorId,
            UUID afterEventId,
            int limit
    );

    UUID persistAndAcknowledge(
            AuthenticationEvent event,
            AuthenticationDetectionAlert alert
    );

    boolean acknowledgeWithoutAlert(AuthenticationEvent event);
}
