package dev.kayquemiguel.aegis.detection.application;

import dev.kayquemiguel.aegis.detection.AuthenticationDetectionAlert;
import dev.kayquemiguel.aegis.detection.DetectionAlert;

import java.util.UUID;

/**
 * Application contract for persisting detection alerts.
 *
 * Implementations own storage and transactional details.
 */
public interface DetectionAlertWritePort {

    UUID save(DetectionAlert alert);

    UUID saveAuthentication(AuthenticationDetectionAlert alert);
}
