
package dev.kayquemiguel.aegis.detection.application;

import dev.kayquemiguel.aegis.security.SensorAccessPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class DetectionAlertQueryService {

    private final DetectionAlertReadPort repository;
    private final SensorAccessPolicy accessPolicy;

    public DetectionAlertQueryService(
            DetectionAlertReadPort repository,
            SensorAccessPolicy accessPolicy
    ) {
        this.repository = repository;
        this.accessPolicy = accessPolicy;
    }

    @Transactional(readOnly = true)
    public DetectionAlertPage<DetectionAlertView> search(
            String sensorId,
            String ruleId,
            int page,
            int size,
            Authentication authentication
    ) {
        DetectionAlertPageRequest request =
                new DetectionAlertPageRequest(page, size);

        DetectionAlertPage<DetectionAlertView> result;

        if (sensorId != null) {
            // Nao basta confiar no filtro fornecido
            // pelo cliente. Ele deve estar autorizado.
            accessPolicy.requireRead(
                    authentication,
                    sensorId
            );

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

        } else if (accessPolicy.isAdmin(authentication)) {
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
            if (!accessPolicy.isAnalyst(authentication)) {
                throw new DetectionAlertAccessDeniedException(
                        "Alert access denied"
                );
            }

            Set<String> permitted =
                    accessPolicy.permittedSensors(
                            authentication
                    );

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
            Authentication authentication
    ) {
        return repository.findById(id)
                .filter(entity ->
                        accessPolicy.canRead(
                                authentication,
                                entity.sensorId()
                        )
                );
    }
}
