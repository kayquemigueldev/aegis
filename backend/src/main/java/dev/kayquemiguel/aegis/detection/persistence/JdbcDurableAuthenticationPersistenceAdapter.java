package dev.kayquemiguel.aegis.detection.persistence;

import dev.kayquemiguel.aegis.detection.AuthenticationDetectionAlert;
import dev.kayquemiguel.aegis.detection.application.DurableAuthenticationPersistencePort;
import dev.kayquemiguel.aegis.domain.event.AuthenticationEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcDurableAuthenticationPersistenceAdapter
        implements DurableAuthenticationPersistencePort {

    private static final long PROCESSING_LOCK = 4101003L;

    private final AuthenticationEventInbox inbox;
    private final AuthenticationAlertCommitService commits;
    private final JdbcTemplate jdbc;

    public JdbcDurableAuthenticationPersistenceAdapter(
            AuthenticationEventInbox inbox,
            AuthenticationAlertCommitService commits,
            JdbcTemplate jdbc
    ) {
        this.inbox = Objects.requireNonNull(inbox);
        this.commits = Objects.requireNonNull(commits);
        this.jdbc = Objects.requireNonNull(jdbc);
    }

    @Override
    public void acquireProcessingLock() {
        jdbc.queryForObject(
                "SELECT pg_advisory_xact_lock(?)",
                Object.class,
                PROCESSING_LOCK
        );
    }

    @Override
    public boolean record(AuthenticationEvent event) {
        return inbox.record(event);
    }

    @Override
    public Instant earliestPending() {
        Timestamp timestamp = jdbc.queryForObject(
                "SELECT MIN(ingested_at) FROM auth_event_inbox WHERE processed = FALSE",
                Timestamp.class
        );
        return timestamp == null ? null : timestamp.toInstant();
    }

    @Override
    public Optional<UUID> findProcessedAlertId(
            String sensorId, UUID eventId
    ) {
        List<UUID> ids = jdbc.query(
                """
                SELECT alert_id
                FROM auth_event_inbox
                WHERE sensor_id = ?
                  AND event_id = ?
                  AND processed = TRUE
                  AND alert_id IS NOT NULL
                """,
                (rs, rowNum) -> rs.getObject("alert_id", UUID.class),
                sensorId,
                eventId
        );
        return ids.stream().findFirst();
    }

    @Override
    public List<ReplayEntry> findReplayEntriesSince(
            Instant fromInclusive,
            Instant afterIngestedAt,
            String afterSensorId,
            UUID afterEventId,
            int limit
    ) {
        return inbox.findReplayEntriesSince(
                fromInclusive,
                afterIngestedAt,
                afterSensorId,
                afterEventId,
                limit
        ).stream()
                .map(entry -> new ReplayEntry(
                        entry.event(), entry.processed()
                ))
                .toList();
    }

    @Override
    public UUID persistAndAcknowledge(
            AuthenticationEvent event,
            AuthenticationDetectionAlert alert
    ) {
        return commits.persistAndAcknowledge(event, alert);
    }

    @Override
    public boolean acknowledgeWithoutAlert(AuthenticationEvent event) {
        return commits.acknowledgeWithoutAlert(event);
    }
}
