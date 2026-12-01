
package dev.kayquemiguel.aegis.security.application;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
public class SecurityAuditService {

    public static final class InvalidAuditQueryException
            extends RuntimeException {

        public InvalidAuditQueryException(String message) {
            super(message);
        }
    }

    private static final Set<String> ACTIONS = Set.of(
            "USER_CREATED",
            "USER_SENSORS_UPDATED",
            "USER_STATUS_UPDATED",
            "ADMIN_PASSWORD_CHANGED"
    );

    private final SecurityAuditWritePort auditWritePort;
    private final SecurityAuditReadPort auditReadPort;

    public SecurityAuditService(
            SecurityAuditWritePort auditWritePort,
            SecurityAuditReadPort auditReadPort
    ) {
        this.auditWritePort = auditWritePort;
        this.auditReadPort = auditReadPort;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            String action,
            UUID targetUserId,
            String targetUsername,
            String details
    ) {
        if (!ACTIONS.contains(action)) {
            throw new IllegalArgumentException(
                    "Unsupported audit action"
            );
        }

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || authentication.getAuthorities()
                .stream()
                .noneMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority()
                        )
                )) {
            throw new IllegalStateException(
                    "Authenticated administrator required "
                            + "for audit recording"
            );
        }

        auditWritePort.insert(
                UUID.randomUUID(),
                authentication.getName(),
                action,
                targetUserId,
                targetUsername,
                details
        );
    }

    @Transactional(readOnly = true)
    public SecurityAuditReadPort.AuditPage findEvents(
            int page,
            int size,
            String actor,
            String action
    ) {
        if (page < 0 || page > 10000
                || size < 1 || size > 100) {
            throw new InvalidAuditQueryException(
                    "Invalid pagination parameters"
            );
        }

        if (actor != null
                && (actor.isBlank()
                || actor.length() > 64
                || !actor.matches(
                "[A-Za-z0-9][A-Za-z0-9._-]*"
        ))) {
            throw new InvalidAuditQueryException(
                    "Invalid actor filter"
            );
        }

        if (action != null && !ACTIONS.contains(action)) {
            throw new InvalidAuditQueryException(
                    "Invalid audit action"
            );
        }

        return auditReadPort.findEvents(
                page, size, actor, action
        );
    }
}
