
package dev.kayquemiguel.aegis.detection.api;

import dev.kayquemiguel.aegis.detection.application.DetectionAlertPage;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertView;

import java.util.List;

public record DetectionAlertPageResponse(
        List<DetectionAlertResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public DetectionAlertPageResponse {
        content = List.copyOf(content);
    }

    public static DetectionAlertPageResponse from(
            DetectionAlertPage<DetectionAlertView> result
    ) {
        return new DetectionAlertPageResponse(
                result.content().stream()
                        .map(DetectionAlertResponse::from)
                        .toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.last()
        );
    }
}
