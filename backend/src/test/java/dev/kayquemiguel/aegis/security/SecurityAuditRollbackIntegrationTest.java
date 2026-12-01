package dev.kayquemiguel.aegis.security;

import dev.kayquemiguel.aegis.security.application.SecurityAuditService;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "aegis.security.mode=database",
        "aegis.bootstrap.admin.username=",
        "aegis.bootstrap.admin.password="
})
class SecurityAuditRollbackIntegrationTest {

    @Autowired
    private SecurityAuditService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldRollbackAuditEventWhenTransactionFails() {

        String targetUsername =
                "rollback-" + UUID.randomUUID();

        SecurityContext originalContext =
                SecurityContextHolder.getContext();

        SecurityContext testContext =
                SecurityContextHolder.createEmptyContext();

        testContext.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "rollback-admin",
                        null,
                        List.of(new SimpleGrantedAuthority(
                                "ROLE_ADMIN"
                        ))
                )
        );

        SecurityContextHolder.setContext(testContext);

        try {
            assertThrows(
                    IllegalStateException.class,
                    () -> new TransactionTemplate(
                            transactionManager
                    ).executeWithoutResult(status -> {

                        service.record(
                                "USER_CREATED",
                                null,
                                targetUsername,
                                "rollback integration test"
                        );

                        // O evento existe na transação atual.
                        assertEquals(
                                1L,
                                eventCount(targetUsername)
                        );

                        // Força rollback após a gravação.
                        throw new IllegalStateException(
                                "forced transaction rollback"
                        );
                    })
            );

            // Uma nova consulta não pode enxergar o evento.
            assertEquals(
                    0L,
                    eventCount(targetUsername)
            );

        } finally {
            SecurityContextHolder.setContext(
                    originalContext
            );
        }
    }

    private long eventCount(String targetUsername) {

        Long count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM aegis_security_audit_log
                WHERE action = ?
                  AND target_username = ?
                """,
                Long.class,
                "USER_CREATED",
                targetUsername
        );

        return count == null ? 0L : count;
    }
}
