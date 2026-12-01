package dev.kayquemiguel.aegis.security;

import dev.kayquemiguel.aegis.security.application.AdminUserService;
import dev.kayquemiguel.aegis.security.application.AdminUserView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "aegis.security.mode=database",
        "aegis.bootstrap.admin.username=",
        "aegis.bootstrap.admin.password="
})
class AdminAnalystCreationRollbackIntegrationTest {

    @Autowired
    private AdminUserService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void analystCreationMustRollbackUserSensorsAndAudit() {
        String username = "rollback-analyst-" + UUID.randomUUID();
        String password = "TestAnalystPassword2026!";
        String sensorId = "rollback-sensor-" +
                UUID.randomUUID().toString().substring(0, 8);

        AtomicReference<UUID> createdId = new AtomicReference<>();

        SecurityContext previous = SecurityContextHolder.getContext();
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "rollback-test-admin",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                )
        );

        SecurityContextHolder.setContext(context);

        try {
            TransactionTemplate transaction =
                    new TransactionTemplate(transactionManager);

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class,
                    () -> transaction.executeWithoutResult(status -> {
                        AdminUserView created = service.createAnalyst(
                                username,
                                password,
                                Set.of(sensorId)
                        );

                        createdId.set(created.id());

                        assertEquals(
                                1L,
                                count(
                                        "SELECT COUNT(*) FROM aegis_users WHERE id = ?",
                                        created.id()
                                )
                        );

                        assertEquals(
                                1L,
                                count(
                                        """
                                        SELECT COUNT(*)
                                        FROM aegis_user_sensors
                                        WHERE user_id = ?
                                          AND sensor_id = ?
                                        """,
                                        created.id(),
                                        sensorId
                                )
                        );

                        assertEquals(
                                1L,
                                count(
                                        """
                                        SELECT COUNT(*)
                                        FROM aegis_security_audit_log
                                        WHERE action = 'USER_CREATED'
                                          AND target_user_id = ?
                                        """,
                                        created.id()
                                )
                        );

                        throw new IllegalStateException(
                                "intentional-analyst-creation-rollback"
                        );
                    })
            );

            assertEquals(
                    "intentional-analyst-creation-rollback",
                    failure.getMessage()
            );

            UUID id = createdId.get();
            assertNotNull(id);

            assertEquals(
                    0L,
                    count(
                            "SELECT COUNT(*) FROM aegis_users WHERE id = ?",
                            id
                    )
            );

            assertEquals(
                    0L,
                    count(
                            """
                            SELECT COUNT(*)
                            FROM aegis_user_sensors
                            WHERE user_id = ?
                            """,
                            id
                    )
            );

            assertEquals(
                    0L,
                    count(
                            """
                            SELECT COUNT(*)
                            FROM aegis_security_audit_log
                            WHERE action = 'USER_CREATED'
                              AND target_user_id = ?
                            """,
                            id
                    )
            );
        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }

    private long count(String sql, Object... args) {
        Long result = jdbc.queryForObject(
                sql,
                Long.class,
                args
        );

        return java.util.Objects.requireNonNull(result);
    }
}
