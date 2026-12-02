package dev.kayquemiguel.aegis.detection.application;

/**
 * Framework-independent alert pagination request.
 */
public record DetectionAlertPageRequest(
        int page,
        int size
) {
    public DetectionAlertPageRequest {
        if (page < 0 || size < 1) {
            throw new IllegalArgumentException(
                    "Invalid page or size"
            );
        }
    }
}
