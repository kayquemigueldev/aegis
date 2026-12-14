
package dev.kayquemiguel.aegis.security.application;

import org.springframework.stereotype.Service;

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
    private final SecurityAuditActorPort actorPort;
    private final AdminTransactionPort transactions;

    public SecurityAuditService(
            SecurityAuditWritePort auditWritePort,
            SecurityAuditReadPort auditReadPort,
            SecurityAuditActorPort actorPort,
            AdminTransactionPort transactions
    ) {
        this.auditWritePort = auditWritePort;
        this.auditReadPort = auditReadPort;
        this.actorPort = actorPort;
        this.transactions = transactions;
    }

    public void record(
            String action,
            UUID targetUserId,
            String targetUsername,
            String details
    ) {
        transactions.mandatory(() -> {
            if (!ACTIONS.contains(action)) {
                throw new IllegalArgumentException(
                        "Unsupported audit action"
                );
            }

            String actorUsername = actorPort.requireAdminUsername();

            auditWritePort.insert(
                    UUID.randomUUID(),
                    actorUsername,
                    action,
                    targetUserId,
                    targetUsername,
                    details
            );
        });
    }

    public SecurityAuditReadPort.AuditPage findEvents(
            int page,
            int size,
            String actor,
            String action
    ) {
        return transactions.readOnly(() -> {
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
        });
    }
}
