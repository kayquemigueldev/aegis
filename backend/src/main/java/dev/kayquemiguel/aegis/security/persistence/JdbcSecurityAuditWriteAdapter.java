package dev.kayquemiguel.aegis.security.persistence;

import dev.kayquemiguel.aegis.security.application.SecurityAuditWritePort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * JDBC adapter for recording security audit events.
 *
 * Participates in the caller's existing transaction.
 */
@Repository
public class JdbcSecurityAuditWriteAdapter
        implements SecurityAuditWritePort {

    private final JdbcTemplate jdbc;

    public JdbcSecurityAuditWriteAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(
            UUID id,
            String actorUsername,
            String action,
            UUID targetUserId,
            String targetUsername,
            String details
    ) {
        jdbc.update(
                """
                INSERT INTO aegis_security_audit_log (
                    id,
                    actor_username,
                    action,
                    target_user_id,
                    target_username,
                    details
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                id,
                actorUsername,
                action,
                targetUserId,
                targetUsername,
                details
        );
    }
}
