
package dev.kayquemiguel.aegis.detection.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class DetectionAlertQueryService {

    private final DetectionAlertReadPort repository;

    public DetectionAlertQueryService(
            DetectionAlertReadPort repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public DetectionAlertPage<DetectionAlertView> search(
            String sensorId,
            String ruleId,
            int page,
            int size,
            DetectionAlertAccessContext accessContext
    ) {
        DetectionAlertPageRequest request =
                new DetectionAlertPageRequest(page, size);

        DetectionAlertPage<DetectionAlertView> result;

        if (sensorId != null) {
            // Nao basta confiar no filtro fornecido
            // pelo cliente. Ele deve estar autorizado.
            if (accessContext == null
                    || !accessContext.canRead(sensorId)) {
                throw new DetectionAlertAccessDeniedException(
                        "Sensor access denied"
                );
            }

            if (ruleId != null) {
                result = repository.findBySensorIdAndRuleId(
                        sensorId,
                        ruleId,
                        request
                );
            } else {
                result = repository.findBySensorId(
                        sensorId,
                        request
                );
            }

        } else if (accessContext != null && accessContext.admin()) {
            // Somente ADMIN pode consultar globalmente.
            if (ruleId != null) {
                result = repository.findByRuleId(
                        ruleId,
                        request
                );
            } else {
                result = repository.findAll(request);
            }

        } else {
            // Apenas analistas podem consultar os
            // sensores associados às suas permissões.
            if (accessContext == null || !accessContext.analyst()) {
                throw new DetectionAlertAccessDeniedException(
                        "Alert access denied"
                );
            }

            Set<String> permitted =
                    accessContext.permittedSensors();

            if (permitted.isEmpty()) {
                result = DetectionAlertPage.empty(request);
            } else if (ruleId != null) {
                result =
                        repository.findBySensorIdInAndRuleId(
                                permitted,
                                ruleId,
                                request
                        );
            } else {
                result = repository.findBySensorIdIn(
                        permitted,
                        request
                );
            }
        }

        return result;
    }

    @Transactional(readOnly = true)
    public Optional<DetectionAlertView> findById(
            UUID id,
            DetectionAlertAccessContext accessContext
    ) {
        return repository.findById(id)
                .filter(entity ->
                        accessContext != null
                                && accessContext.canRead(
                                        entity.sensorId()
                                )
                );
    }
}
