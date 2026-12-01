package dev.kayquemiguel.aegis.security.application;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface SecurityAuditReadPort {

    public record AuditEvent(
            UUID id,
            String actorUsername,
            String action,
            UUID targetUserId,
            String targetUsername,
            String details,
            OffsetDateTime occurredAt
    ) {
    }

    public record AuditPage(
            List<AuditEvent> content,
            int page,
            int size,
            long totalElements
    ) {
    }

    AuditPage findEvents(
            int page,
            int size,
            String actor,
            String action
    );
}
