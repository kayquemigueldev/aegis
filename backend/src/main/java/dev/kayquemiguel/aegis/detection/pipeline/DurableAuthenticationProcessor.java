package dev.kayquemiguel.aegis.detection.pipeline;

import dev.kayquemiguel.aegis.detection.BruteForceDetector;
import dev.kayquemiguel.aegis.detection.application.DurableAuthenticationPersistencePort;
import dev.kayquemiguel.aegis.domain.event.AuthenticationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class DurableAuthenticationProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(
                    DurableAuthenticationProcessor.class
            );


    private static final int PAGE_SIZE = 500;
    private static final int RECOVERY_BATCH_SIZE = 500;

    private final DurableAuthenticationPersistencePort persistence;

    public DurableAuthenticationProcessor(
            DurableAuthenticationPersistencePort persistence
    ) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    @Transactional(timeout = 120)
    public Optional<UUID> process(AuthenticationEvent incoming) {
        Objects.requireNonNull(incoming, "event required");

        // Transaction-scoped across application instances.
        persistence.acquireProcessingLock();

        // Duplicates are validated against their original payload.
        persistence.record(incoming);

        replayAndAcknowledge(persistence.earliestPending(), Integer.MAX_VALUE);

        return persistence.findProcessedAlertId(
                incoming.sensorId(),
                incoming.id()
        );
    }

    @Transactional(timeout = 120)
    public int recoverPending() {
        persistence.acquireProcessingLock();

        return replayAndAcknowledge(
                persistence.earliestPending(),
                RECOVERY_BATCH_SIZE
        );
    }

    private int replayAndAcknowledge(
            Instant earliestPending,
            int maxAcknowledged
    ) {
        if (earliestPending == null) {
            return 0;
        }

        long startedAt = System.nanoTime();
        int pagesScanned = 0;
        long eventsScanned = 0;
        int eventsAcknowledged = 0;

        Instant lowerBound = earliestPending.minus(
                Duration.ofMinutes(10)
        );
        BruteForceDetector detector = new BruteForceDetector(
                Duration.ofSeconds(60), 5
        );

        Instant cursorTime = null;
        String cursorSensor = null;
        UUID cursorEvent = null;

        while (true) {
            List<DurableAuthenticationPersistencePort.ReplayEntry> page =
                    persistence.findReplayEntriesSince(
                            lowerBound,
                            cursorTime,
                            cursorSensor,
                            cursorEvent,
                            PAGE_SIZE
                    );

            if (page.isEmpty()) {
                break;
            }

            pagesScanned++;
            eventsScanned += page.size();

            for (var entry : page) {
                AuthenticationEvent event = entry.event();
                var detection = detector.evaluate(event);

                if (!entry.processed()) {
                    if (detection.isPresent()) {
                        persistence.persistAndAcknowledge(
                                event,
                                detection.orElseThrow()
                        );
                    } else {
                        persistence.acknowledgeWithoutAlert(event);
                    }

                    eventsAcknowledged++;
                }

                cursorTime = event.ingestedAt();
                cursorSensor = event.sensorId();
                cursorEvent = event.id();

                if (eventsAcknowledged >= maxAcknowledged) {
                    break;
                }
            }

            if (eventsAcknowledged >= maxAcknowledged
                    || page.size() < PAGE_SIZE) {
                break;
            }
        }

        long elapsedMillis =
                java.util.concurrent.TimeUnit.NANOSECONDS
                        .toMillis(System.nanoTime() - startedAt);

        log.info(
                "AEGIS-101 replay examined: pages={}, "
                + "events={}, acknowledged={}, elapsedMs={}",
                pagesScanned,
                eventsScanned,
                eventsAcknowledged,
                elapsedMillis
        );

        return eventsAcknowledged;
    }

}
