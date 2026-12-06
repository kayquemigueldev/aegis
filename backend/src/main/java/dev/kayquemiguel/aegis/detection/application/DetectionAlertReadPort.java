package dev.kayquemiguel.aegis.detection.application;


import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Read operations required by alert query use cases.
 *
 * Implementations may use JPA, but callers do not
 * depend on persistence entities or repositories.
 */
public interface DetectionAlertReadPort {

    DetectionAlertPage<DetectionAlertView> findAll(
            DetectionAlertPageRequest request
    );

    DetectionAlertPage<DetectionAlertView> findBySensorId(
            String sensorId,
            DetectionAlertPageRequest request
    );

    DetectionAlertPage<DetectionAlertView> findByRuleId(
            String ruleId,
            DetectionAlertPageRequest request
    );

    DetectionAlertPage<DetectionAlertView> findBySensorIdAndRuleId(
            String sensorId,
            String ruleId,
            DetectionAlertPageRequest request
    );

    DetectionAlertPage<DetectionAlertView> findBySensorIdIn(
            Collection<String> sensorIds,
            DetectionAlertPageRequest request
    );

    DetectionAlertPage<DetectionAlertView> findBySensorIdInAndRuleId(
            Collection<String> sensorIds,
            String ruleId,
            DetectionAlertPageRequest request
    );

    Optional<DetectionAlertView> findById(
            UUID id
    );
}
