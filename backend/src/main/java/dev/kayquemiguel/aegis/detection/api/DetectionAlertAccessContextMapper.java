package dev.kayquemiguel.aegis.detection.api;

import dev.kayquemiguel.aegis.detection.application.DetectionAlertAccessContext;
import dev.kayquemiguel.aegis.security.SensorAccessPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Translates trusted Spring Security authentication
 * into application authorization data.
 */
@Component
public class DetectionAlertAccessContextMapper {

    private final SensorAccessPolicy accessPolicy;

    public DetectionAlertAccessContextMapper(
            SensorAccessPolicy accessPolicy
    ) {
        this.accessPolicy = accessPolicy;
    }

    public DetectionAlertAccessContext from(
            Authentication authentication
    ) {
        return new DetectionAlertAccessContext(
                accessPolicy.isAdmin(authentication),
                accessPolicy.isAnalyst(authentication),
                accessPolicy.permittedSensors(authentication)
        );
    }
}
