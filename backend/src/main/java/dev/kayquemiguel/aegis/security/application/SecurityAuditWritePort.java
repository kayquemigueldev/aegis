package dev.kayquemiguel.aegis.security.application;

import java.util.UUID;

/**
 * Persistence contract for security audit event writes.
 */
public interface SecurityAuditWritePort {

    void insert(
            UUID id,
            String actorUsername,
            String action,
            UUID targetUserId,
            String targetUsername,
            String details
    );
}
