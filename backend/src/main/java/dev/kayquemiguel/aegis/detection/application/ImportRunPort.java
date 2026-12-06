package dev.kayquemiguel.aegis.detection.application;

import dev.kayquemiguel.aegis.ingestion.suricata.ImportReport;

/**
 * Contract for claiming and completing import runs.
 * Storage and concurrency details belong to implementations.
 */
public interface ImportRunPort {

    boolean claim(String sensorId, String fileSha256);

    ImportReport previousReport(
            String sensorId,
            String fileSha256
    );

    void complete(
            String sensorId,
            String fileSha256,
            ImportReport report,
            long persistedAlerts
    );
}
