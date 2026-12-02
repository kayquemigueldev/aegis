package dev.kayquemiguel.aegis.detection.persistence;

import dev.kayquemiguel.aegis.detection.application.DetectionAlertPage;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertPageRequest;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertReadPort;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of the alert read port.
 */
@Repository
public class JpaDetectionAlertReadAdapter
        implements DetectionAlertReadPort {

    private final DetectionAlertRepository repository;

    public JpaDetectionAlertReadAdapter(
            DetectionAlertRepository repository
    ) {
        this.repository = repository;
    }

    private static Pageable toPageable(
            DetectionAlertPageRequest request
    ) {
        return PageRequest.of(
                request.page(),
                request.size(),
                Sort.by(
                        Sort.Order.desc("detectedAt"),
                        Sort.Order.desc("id")
                )
        );
    }

    private static DetectionAlertPage<DetectionAlertView> toPage(
            Page<DetectionAlertView> result
    ) {
        return new DetectionAlertPage<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findAll(
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findAll(toPageable(request))
                        .map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findBySensorId(
            String sensorId,
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findBySensorId(
                        sensorId, toPageable(request)
                ).map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findByRuleId(
            String ruleId,
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findByRuleId(
                        ruleId, toPageable(request)
                ).map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findBySensorIdAndRuleId(
            String sensorId,
            String ruleId,
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findBySensorIdAndRuleId(
                        sensorId, ruleId, toPageable(request)
                ).map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findBySensorIdIn(
            Collection<String> sensorIds,
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findBySensorIdIn(
                        sensorIds, toPageable(request)
                ).map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public DetectionAlertPage<DetectionAlertView> findBySensorIdInAndRuleId(
            Collection<String> sensorIds,
            String ruleId,
            DetectionAlertPageRequest request
    ) {
        return toPage(
                repository.findBySensorIdInAndRuleId(
                        sensorIds, ruleId, toPageable(request)
                ).map(DetectionAlertViewMapper::from)
        );
    }

    @Override
    public Optional<DetectionAlertView> findById(
            UUID id
    ) {
        return repository.findById(id)
                .map(DetectionAlertViewMapper::from);
    }
}
