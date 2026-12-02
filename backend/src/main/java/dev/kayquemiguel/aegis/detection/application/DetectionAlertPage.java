package dev.kayquemiguel.aegis.detection.application;

import java.util.List;

/**
 * Framework-independent paginated result.
 */
public record DetectionAlertPage<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public DetectionAlertPage {
        content = List.copyOf(content);
    }

    public static <T> DetectionAlertPage<T> empty(
            DetectionAlertPageRequest request
    ) {
        return new DetectionAlertPage<>(
                List.of(),
                request.page(),
                request.size(),
                0L,
                0,
                true
        );
    }
}
