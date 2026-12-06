package dev.kayquemiguel.aegis.detection.application;

import java.util.Objects;
import java.util.Set;

/**
 * Authorization information supplied by a trusted adapter.
 *
 * Contains no Spring Security types.
 */
public record DetectionAlertAccessContext(
        boolean admin,
        boolean analyst,
        Set<String> permittedSensors
) {
    public DetectionAlertAccessContext {
        permittedSensors = Set.copyOf(
                Objects.requireNonNull(permittedSensors)
        );
    }

    public boolean canRead(String sensorId) {
        if (admin) {
            return true;
        }

        return analyst
                && sensorId != null
                && permittedSensors.contains(sensorId);
    }
}
