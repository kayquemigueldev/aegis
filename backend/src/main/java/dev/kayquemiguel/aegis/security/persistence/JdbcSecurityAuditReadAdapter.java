package dev.kayquemiguel.aegis.security.persistence;

import dev.kayquemiguel.aegis.security.application.SecurityAuditReadPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class JdbcSecurityAuditReadAdapter
        implements SecurityAuditReadPort {

    private final JdbcTemplate jdbc;

    public JdbcSecurityAuditReadAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public AuditPage findEvents(
            int page,
            int size,
            String actor,
            String action
    ) {
        StringBuilder where =
                new StringBuilder(" WHERE 1 = 1");

        List<Object> arguments = new ArrayList<>();

        if (actor != null) {
            where.append(" AND actor_username = ?");
            arguments.add(actor);
        }

        if (action != null) {
            where.append(" AND action = ?");
            arguments.add(action);
        }

        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) "
                        + "FROM aegis_security_audit_log"
                        + where,
                Long.class,
                arguments.toArray()
        );

        String query = """
                SELECT
                    id,
                    actor_username,
                    action,
                    target_user_id,
                    target_username,
                    details,
                    occurred_at
                FROM aegis_security_audit_log
                """
                + where
                + """
                 ORDER BY occurred_at DESC, id DESC
                 LIMIT ? OFFSET ?
                """;

        List<Object> pageArguments =
                new ArrayList<>(arguments);

        pageArguments.add(size);
        pageArguments.add(page * size);

        List<AuditEvent> events = jdbc.query(
                query,
                (rs, rowNum) -> new AuditEvent(
                        rs.getObject("id", UUID.class),
                        rs.getString("actor_username"),
                        rs.getString("action"),
                        rs.getObject(
                                "target_user_id",
                                UUID.class
                        ),
                        rs.getString("target_username"),
                        rs.getString("details"),
                        rs.getObject(
                                "occurred_at",
                                OffsetDateTime.class
                        )
                ),
                pageArguments.toArray()
        );

        return new AuditPage(
                events,
                page,
                size,
                count == null ? 0L : count
        );
    }
}
